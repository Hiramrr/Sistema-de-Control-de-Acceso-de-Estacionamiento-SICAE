package uv.listi.ms_vehiculos.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uv.listi.ms_vehiculos.dto.ActualizarVehiculoRequest;
import uv.listi.ms_vehiculos.dto.CambiarEstatusRequest;
import uv.listi.ms_vehiculos.dto.RegistrarVehiculoRequest;
import uv.listi.ms_vehiculos.pojo.Vehiculo;
import uv.listi.ms_vehiculos.service.VehiculoService;

@RestController
public class VehiculoController {

    private final VehiculoService vehiculoService;

    public VehiculoController(VehiculoService vehiculoService) {
        this.vehiculoService = vehiculoService;
    }

    @GetMapping("/api/vehicles")
    public Map<String, Object> buscarVehiculos(@RequestParam Integer idUsuario, HttpServletRequest httpRequest) {
        return Map.of("vehiculos", vehiculoService.buscarPorUsuario(
                idUsuario,
                (Integer) httpRequest.getAttribute("idUsuario"),
                (Integer) httpRequest.getAttribute("idRol")));
    }

    @PostMapping("/api/vehicles")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> registrar(@RequestBody RegistrarVehiculoRequest request, HttpServletRequest httpRequest) {
        Vehiculo vehiculo = vehiculoService.registrar(
                request,
                (Integer) httpRequest.getAttribute("idUsuario"),
                (Integer) httpRequest.getAttribute("idRol"));
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("mensaje", "Vehiculo registrado correctamente");
        respuesta.put("vehiculo", vehiculo);
        return respuesta;
    }

    @PutMapping("/api/vehicles/{idVehiculo}")
    public Map<String, Object> actualizar(@PathVariable Integer idVehiculo,
            @RequestBody ActualizarVehiculoRequest request,
            HttpServletRequest httpRequest) {
        Vehiculo vehiculo = vehiculoService.actualizar(
                idVehiculo,
                request,
                (Integer) httpRequest.getAttribute("idUsuario"),
                (Integer) httpRequest.getAttribute("idRol"));
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("mensaje", "Vehiculo actualizado correctamente");
        respuesta.put("vehiculo", vehiculo);
        return respuesta;
    }

    @PatchMapping("/api/vehicles/{idVehiculo}/status")
    public Map<String, Object> cambiarEstatus(@PathVariable Integer idVehiculo,
            @RequestBody CambiarEstatusRequest request,
            HttpServletRequest httpRequest) {
        Vehiculo vehiculo = vehiculoService.cambiarEstatus(
                idVehiculo,
                request.activo(),
                (Integer) httpRequest.getAttribute("idUsuario"),
                (Integer) httpRequest.getAttribute("idRol"));
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("mensaje", "Estatus de vehiculo actualizado correctamente");
        respuesta.put("vehiculo", vehiculo);
        return respuesta;
    }

    @GetMapping("/api/catalogs/brands")
    public Map<String, Object> obtenerMarcas() {
        return Map.of("marcas", vehiculoService.obtenerMarcas());
    }

    @GetMapping("/api/catalogs/models")
    public Map<String, Object> obtenerModelos(@RequestParam(required = false) Integer idMarca) {
        return Map.of("modelos", vehiculoService.obtenerModelos(idMarca));
    }
}
