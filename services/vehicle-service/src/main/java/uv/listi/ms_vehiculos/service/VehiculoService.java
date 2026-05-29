package uv.listi.ms_vehiculos.service;

import java.time.Year;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import uv.listi.ms_vehiculos.dto.ActualizarVehiculoRequest;
import uv.listi.ms_vehiculos.dto.MarcaDTO;
import uv.listi.ms_vehiculos.dto.ModeloDTO;
import uv.listi.ms_vehiculos.dto.RegistrarVehiculoRequest;
import uv.listi.ms_vehiculos.exception.ApiException;
import uv.listi.ms_vehiculos.pojo.Vehiculo;
import uv.listi.ms_vehiculos.repository.VehiculoRepository;

@Service
public class VehiculoService {

    private static final int ROL_ADMINISTRADOR = 1;
    private final VehiculoRepository vehiculoRepository;

    public VehiculoService(VehiculoRepository vehiculoRepository) {
        this.vehiculoRepository = vehiculoRepository;
    }

    public List<Vehiculo> buscarPorUsuario(Integer idUsuario, Integer idUsuarioToken, Integer idRolToken) {
        validarObligatorio(idUsuario, "idUsuario");
        validarPropietarioOAdministrador(idUsuario, idUsuarioToken, idRolToken);
        return vehiculoRepository.buscarPorUsuario(idUsuario);
    }

    public Vehiculo registrar(RegistrarVehiculoRequest request, Integer idUsuarioToken, Integer idRolToken) {
        validarRegistro(request);
        validarPropietarioOAdministrador(request.idUsuario(), idUsuarioToken, idRolToken);

        if (vehiculoRepository.contarActivosPorUsuario(request.idUsuario()) >= 4) {
            throw new ApiException(HttpStatus.CONFLICT, "El usuario ya tiene 4 vehiculos activos");
        }
        String placa = normalizarPlaca(request.placa());
        if (vehiculoRepository.contarPorPlaca(placa) > 0) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un vehiculo con la misma placa");
        }

        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setIdUsuario(request.idUsuario());
        vehiculo.setIdModelo(request.idModelo());
        vehiculo.setPlaca(placa);
        vehiculo.setColor(request.color().trim());
        vehiculo.setAnio(request.anio());
        vehiculo.setDescripcion(limpiar(request.descripcion()));
        vehiculoRepository.registrar(vehiculo);
        return vehiculoRepository.buscarPorId(vehiculo.getIdVehiculo());
    }

    public Vehiculo actualizar(Integer idVehiculo, ActualizarVehiculoRequest request,
            Integer idUsuarioToken, Integer idRolToken) {
        validarObligatorio(idVehiculo, "idVehiculo");
        validarActualizacion(request);
        Vehiculo actual = buscarPorId(idVehiculo);
        validarPropietarioOAdministrador(actual.getIdUsuario(), idUsuarioToken, idRolToken);

        String placa = normalizarPlaca(request.placa());
        if (vehiculoRepository.contarPorPlacaExcluyendoId(placa, idVehiculo) > 0) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe otro vehiculo con la misma placa");
        }

        actual.setIdModelo(request.idModelo());
        actual.setPlaca(placa);
        actual.setColor(request.color().trim());
        actual.setAnio(request.anio());
        actual.setDescripcion(limpiar(request.descripcion()));
        vehiculoRepository.actualizar(actual);
        return vehiculoRepository.buscarPorId(idVehiculo);
    }

    public Vehiculo cambiarEstatus(Integer idVehiculo, Boolean activo, Integer idUsuarioToken, Integer idRolToken) {
        validarObligatorio(idVehiculo, "idVehiculo");
        validarObligatorio(activo, "activo");
        Vehiculo actual = buscarPorId(idVehiculo);
        validarPropietarioOAdministrador(actual.getIdUsuario(), idUsuarioToken, idRolToken);

        if (Boolean.TRUE.equals(activo)
                && !Boolean.TRUE.equals(actual.getActivo())
                && vehiculoRepository.contarActivosPorUsuario(actual.getIdUsuario()) >= 4) {
            throw new ApiException(HttpStatus.CONFLICT, "No se puede activar porque el usuario ya tiene 4 vehiculos activos");
        }

        vehiculoRepository.cambiarEstatus(idVehiculo, activo);
        return vehiculoRepository.buscarPorId(idVehiculo);
    }

    public Vehiculo buscarPorPlacaInterno(String placa) {
        validarTexto(placa, "placa", 15);
        Vehiculo vehiculo = vehiculoRepository.buscarPorPlaca(normalizarPlaca(placa));
        if (vehiculo == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Vehiculo no encontrado");
        }
        return vehiculo;
    }

    public List<MarcaDTO> obtenerMarcas() {
        return vehiculoRepository.obtenerMarcas();
    }

    public List<ModeloDTO> obtenerModelos(Integer idMarca) {
        if (idMarca == null) {
            return vehiculoRepository.obtenerModelos();
        }
        return vehiculoRepository.obtenerModelosPorMarca(idMarca);
    }

    private Vehiculo buscarPorId(Integer idVehiculo) {
        Vehiculo vehiculo = vehiculoRepository.buscarPorId(idVehiculo);
        if (vehiculo == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Vehiculo no encontrado");
        }
        return vehiculo;
    }

    private void validarRegistro(RegistrarVehiculoRequest request) {
        if (request == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Datos de vehiculo obligatorios");
        }
        validarObligatorio(request.idUsuario(), "idUsuario");
        validarDatosVehiculo(request.idModelo(), request.placa(), request.color(), request.anio(), request.descripcion());
    }

    private void validarActualizacion(ActualizarVehiculoRequest request) {
        if (request == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Datos de vehiculo obligatorios");
        }
        validarDatosVehiculo(request.idModelo(), request.placa(), request.color(), request.anio(), request.descripcion());
    }

    private void validarDatosVehiculo(Integer idModelo, String placa, String color, Integer anio, String descripcion) {
        validarObligatorio(idModelo, "idModelo");
        validarTexto(placa, "placa", 15);
        validarTexto(color, "color", 40);
        validarLongitud(descripcion, "descripcion", 255);
        if (anio == null || anio < 1950 || anio > Year.now().getValue() + 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "anio fuera de rango");
        }
    }

    private void validarPropietarioOAdministrador(Integer idUsuario, Integer idUsuarioToken, Integer idRolToken) {
        if (idRolToken != null && idRolToken == ROL_ADMINISTRADOR) {
            return;
        }
        if (idUsuarioToken == null || !idUsuarioToken.equals(idUsuario)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Solo se pueden administrar vehiculos del usuario autenticado");
        }
    }

    private void validarTexto(String valor, String campo, int longitud) {
        if (valor == null || valor.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, campo + " es obligatorio");
        }
        validarLongitud(valor, campo, longitud);
    }

    private void validarLongitud(String valor, String campo, int longitud) {
        if (valor != null && valor.length() > longitud) {
            throw new ApiException(HttpStatus.BAD_REQUEST, campo + " excede el tamano maximo");
        }
    }

    private void validarObligatorio(Object valor, String campo) {
        if (valor == null || String.valueOf(valor).isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, campo + " es obligatorio");
        }
    }

    private String normalizarPlaca(String placa) {
        return placa.trim().toUpperCase(Locale.ROOT);
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
