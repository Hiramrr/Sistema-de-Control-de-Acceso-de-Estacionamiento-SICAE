package uv.listi.ms_estacionamiento.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uv.listi.ms_estacionamiento.client.DominioClient;
import uv.listi.ms_estacionamiento.dto.EntradaRequest;
import uv.listi.ms_estacionamiento.dto.EntradaResponse;
import uv.listi.ms_estacionamiento.dto.SalidaRequest;
import uv.listi.ms_estacionamiento.dto.SalidaResponse;
import uv.listi.ms_estacionamiento.dto.UsuarioDTO;
import uv.listi.ms_estacionamiento.dto.VehiculoDTO;
import uv.listi.ms_estacionamiento.exception.ApiException;
import uv.listi.ms_estacionamiento.pojo.Espacio;
import uv.listi.ms_estacionamiento.pojo.Movimiento;
import uv.listi.ms_estacionamiento.repository.EstacionamientoRepository;

@Service
public class EstacionamientoService {

    private static final int ROL_ADMINISTRADOR = 1;
    private final EstacionamientoRepository estacionamientoRepository;
    private final DominioClient dominioClient;

    public EstacionamientoService(EstacionamientoRepository estacionamientoRepository, DominioClient dominioClient) {
        this.estacionamientoRepository = estacionamientoRepository;
        this.dominioClient = dominioClient;
    }

    public List<Espacio> obtenerEspacios(boolean disponibles) {
        if (disponibles) {
            return estacionamientoRepository.obtenerEspaciosDisponibles();
        }
        return estacionamientoRepository.obtenerEspacios();
    }

    @Transactional
    public EntradaResponse registrarEntrada(EntradaRequest request) {
        validarEntrada(request);
        String claveUsuario = normalizarClave(request.claveUsuario());
        String placa = normalizarPlaca(request.placa());
        BigDecimal tarifaHora = request.tarifaHora() != null ? request.tarifaHora() : request.tarifa();

        UsuarioDTO usuario = dominioClient.obtenerUsuarioPorClave(claveUsuario);
        if (usuario == null || !Boolean.TRUE.equals(usuario.activo())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "El usuario no esta activo");
        }

        VehiculoDTO vehiculo = dominioClient.obtenerVehiculoPorPlaca(placa);
        validarRelacionUsuarioVehiculo(usuario, vehiculo);

        if (estacionamientoRepository.contarMovimientosAbiertosPorUsuario(usuario.idUsuario()) >= 2) {
            throw new ApiException(HttpStatus.CONFLICT, "El usuario ya tiene 2 vehiculos dentro del estacionamiento");
        }
        if (estacionamientoRepository.buscarAbiertoPorPlaca(placa) != null) {
            throw new ApiException(HttpStatus.CONFLICT, "El vehiculo ya tiene una entrada abierta");
        }

        Espacio espacio = estacionamientoRepository.buscarEspacio(request.idEspacio());
        if (espacio == null || !Boolean.TRUE.equals(espacio.getActivo())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Espacio no encontrado o inactivo");
        }
        if (Boolean.TRUE.equals(espacio.getOcupado())) {
            throw new ApiException(HttpStatus.CONFLICT, "El espacio ya esta ocupado");
        }

        Movimiento movimiento = new Movimiento();
        movimiento.setIdUsuario(usuario.idUsuario());
        movimiento.setClaveUsuario(claveUsuario);
        movimiento.setIdVehiculo(vehiculo.idVehiculo());
        movimiento.setPlaca(placa);
        movimiento.setIdEspacio(request.idEspacio());
        movimiento.setTarifaHora(tarifaHora);
        movimiento.setTiempoEntrada(toLocalDateTime(request.tiempoEntrada()));
        estacionamientoRepository.registrarEntrada(movimiento);
        estacionamientoRepository.actualizarOcupado(request.idEspacio(), true);

        Movimiento registrado = estacionamientoRepository.buscarMovimiento(movimiento.getIdMovimiento());
        return new EntradaResponse(
                registrado.getIdMovimiento(),
                registrado.getTiempoEntrada(),
                registrado.getEspacio(),
                registrado.getTarifaHora());
    }

    @Transactional
    public SalidaResponse registrarSalida(Integer idMovimiento, SalidaRequest request) {
        validarObligatorio(idMovimiento, "idMovimiento");
        validarSalida(request);

        String claveUsuario = normalizarClave(request.claveUsuario());
        String placa = normalizarPlaca(request.placa());
        UsuarioDTO usuario = dominioClient.obtenerUsuarioPorClave(claveUsuario);
        if (usuario == null || !Boolean.TRUE.equals(usuario.activo())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "El usuario no esta activo");
        }
        VehiculoDTO vehiculo = dominioClient.obtenerVehiculoPorPlaca(placa);
        validarRelacionUsuarioVehiculo(usuario, vehiculo);

        Movimiento movimiento = estacionamientoRepository.buscarMovimiento(idMovimiento);
        if (movimiento == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Movimiento no encontrado");
        }
        if (movimiento.getTiempoSalida() != null) {
            throw new ApiException(HttpStatus.CONFLICT, "El movimiento ya tiene salida registrada");
        }
        if (!movimiento.getIdUsuario().equals(usuario.idUsuario())
                || !normalizarPlaca(movimiento.getPlaca()).equals(placa)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "El movimiento no corresponde al usuario y vehiculo indicados");
        }

        LocalDateTime tiempoSalida = toLocalDateTime(request.tiempoSalida());
        if (!tiempoSalida.isAfter(movimiento.getTiempoEntrada())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "tiempoSalida debe ser posterior a tiempoEntrada");
        }

        long minutos = Math.max(1, Duration.between(movimiento.getTiempoEntrada(), tiempoSalida).toMinutes());
        int minutosEstacionado = Math.toIntExact(minutos);
        int horasCobradas = Math.max(1, (int) Math.ceil(minutosEstacionado / 60.0));
        BigDecimal costoTotal = movimiento.getTarifaHora()
                .multiply(BigDecimal.valueOf(horasCobradas))
                .setScale(2, RoundingMode.HALF_UP);

        estacionamientoRepository.registrarSalida(idMovimiento, tiempoSalida, minutosEstacionado, horasCobradas, costoTotal);
        estacionamientoRepository.actualizarOcupado(movimiento.getIdEspacio(), false);

        Movimiento actualizado = estacionamientoRepository.buscarMovimiento(idMovimiento);
        return new SalidaResponse(
                actualizado.getIdMovimiento(),
                actualizado.getTiempoEntrada(),
                actualizado.getTiempoSalida(),
                actualizado.getEspacio(),
                actualizado.getTarifaHora(),
                actualizado.getMinutosEstacionado(),
                actualizado.getHorasCobradas(),
                actualizado.getCostoTotal());
    }

    public List<Movimiento> obtenerHistorial(String claveUsuario, String placa, Integer idRolToken, String claveToken) {
        String clave = claveUsuario == null || claveUsuario.isBlank() ? null : normalizarClave(claveUsuario);
        String placaNormalizada = placa == null || placa.isBlank() ? null : normalizarPlaca(placa);

        if (idRolToken == null || idRolToken != ROL_ADMINISTRADOR) {
            String claveAutenticada = normalizarClave(claveToken);
            if (clave != null && !clave.equals(claveAutenticada)) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Solo se puede consultar el historial propio");
            }
            clave = claveAutenticada;
        }

        if (clave != null && placaNormalizada != null) {
            return estacionamientoRepository.obtenerHistorialPorClaveYPlaca(clave, placaNormalizada);
        }
        if (clave != null) {
            return estacionamientoRepository.obtenerHistorialPorClave(clave);
        }
        if (placaNormalizada != null) {
            return estacionamientoRepository.obtenerHistorialPorPlaca(placaNormalizada);
        }
        return estacionamientoRepository.obtenerHistorial();
    }

    private void validarRelacionUsuarioVehiculo(UsuarioDTO usuario, VehiculoDTO vehiculo) {
        if (vehiculo == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Vehiculo no encontrado");
        }
        if (!Boolean.TRUE.equals(vehiculo.activo())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "El vehiculo no esta activo");
        }
        if (!vehiculo.idUsuario().equals(usuario.idUsuario())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "El vehiculo no pertenece al usuario indicado");
        }
    }

    private void validarEntrada(EntradaRequest request) {
        if (request == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Datos de entrada obligatorios");
        }
        validarTexto(request.claveUsuario(), "claveUsuario", 20);
        validarTexto(request.placa(), "placa", 15);
        validarObligatorio(request.tiempoEntrada(), "tiempoEntrada");
        validarObligatorio(request.idEspacio(), "idEspacio");
        BigDecimal tarifa = request.tarifaHora() != null ? request.tarifaHora() : request.tarifa();
        if (tarifa == null || tarifa.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "tarifaHora debe ser mayor a 0");
        }
    }

    private void validarSalida(SalidaRequest request) {
        if (request == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Datos de salida obligatorios");
        }
        validarTexto(request.claveUsuario(), "claveUsuario", 20);
        validarTexto(request.placa(), "placa", 15);
        validarObligatorio(request.tiempoSalida(), "tiempoSalida");
    }

    private void validarTexto(String valor, String campo, int longitud) {
        if (valor == null || valor.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, campo + " es obligatorio");
        }
        if (valor.length() > longitud) {
            throw new ApiException(HttpStatus.BAD_REQUEST, campo + " excede el tamano maximo");
        }
    }

    private void validarObligatorio(Object valor, String campo) {
        if (valor == null || String.valueOf(valor).isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, campo + " es obligatorio");
        }
    }

    private LocalDateTime toLocalDateTime(java.time.OffsetDateTime fecha) {
        return fecha.atZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
    }

    private String normalizarPlaca(String placa) {
        return placa.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizarClave(String claveUsuario) {
        return claveUsuario.trim().toUpperCase(Locale.ROOT);
    }
}
