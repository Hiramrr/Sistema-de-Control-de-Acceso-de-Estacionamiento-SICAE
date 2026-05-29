package uv.listi.ms_vehiculos.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import uv.listi.ms_vehiculos.exception.ApiException;
import uv.listi.ms_vehiculos.pojo.Vehiculo;
import uv.listi.ms_vehiculos.service.VehiculoService;

@RestController
public class InternalVehiculoController {

    private final VehiculoService vehiculoService;
    private final String internalToken;

    public InternalVehiculoController(VehiculoService vehiculoService,
            @Value("${sicae.internal-token}") String internalToken) {
        this.vehiculoService = vehiculoService;
        this.internalToken = internalToken;
    }

    @GetMapping("/internal/vehicles/by-plate/{placa}")
    public Vehiculo buscarPorPlaca(@PathVariable String placa, HttpServletRequest request) {
        validarTokenInterno(request);
        return vehiculoService.buscarPorPlacaInterno(placa);
    }

    private void validarTokenInterno(HttpServletRequest request) {
        String token = request.getHeader("X-Internal-Token");
        if (token == null || !token.equals(internalToken)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Token interno invalido");
        }
    }
}
