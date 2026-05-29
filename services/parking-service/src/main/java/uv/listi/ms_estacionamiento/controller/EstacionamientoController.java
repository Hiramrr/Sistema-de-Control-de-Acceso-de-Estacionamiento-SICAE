package uv.listi.ms_estacionamiento.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uv.listi.ms_estacionamiento.dto.EntradaRequest;
import uv.listi.ms_estacionamiento.dto.EntradaResponse;
import uv.listi.ms_estacionamiento.dto.SalidaRequest;
import uv.listi.ms_estacionamiento.dto.SalidaResponse;
import uv.listi.ms_estacionamiento.service.EstacionamientoService;

@RestController
public class EstacionamientoController {

    private final EstacionamientoService estacionamientoService;

    public EstacionamientoController(EstacionamientoService estacionamientoService) {
        this.estacionamientoService = estacionamientoService;
    }

    @GetMapping("/api/parking/spaces")
    public Map<String, Object> obtenerEspacios(@RequestParam(required = false) Boolean disponibles) {
        return Map.of("espacios", estacionamientoService.obtenerEspacios(Boolean.TRUE.equals(disponibles)));
    }

    @PostMapping("/api/parking/movements/entry")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> registrarEntrada(@RequestBody EntradaRequest request) {
        EntradaResponse movimiento = estacionamientoService.registrarEntrada(request);
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("mensaje", "Entrada registrada correctamente");
        respuesta.put("movimiento", movimiento);
        return respuesta;
    }

    @PatchMapping("/api/parking/movements/{idMovimiento}/exit")
    public Map<String, Object> registrarSalida(@PathVariable Integer idMovimiento, @RequestBody SalidaRequest request) {
        SalidaResponse movimiento = estacionamientoService.registrarSalida(idMovimiento, request);
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("mensaje", "Salida registrada correctamente");
        respuesta.put("movimiento", movimiento);
        return respuesta;
    }

    @GetMapping("/api/parking/movements")
    public Map<String, Object> obtenerHistorial(@RequestParam(required = false) String claveUsuario,
            @RequestParam(required = false) String placa,
            HttpServletRequest httpRequest) {
        return Map.of("movimientos", estacionamientoService.obtenerHistorial(
                claveUsuario,
                placa,
                (Integer) httpRequest.getAttribute("idRol"),
                (String) httpRequest.getAttribute("claveUsuario")));
    }
}
