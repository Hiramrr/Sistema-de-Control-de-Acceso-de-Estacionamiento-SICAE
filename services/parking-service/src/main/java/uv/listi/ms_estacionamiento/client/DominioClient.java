package uv.listi.ms_estacionamiento.client;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriUtils;
import uv.listi.ms_estacionamiento.dto.UsuarioDTO;
import uv.listi.ms_estacionamiento.dto.VehiculoDTO;
import uv.listi.ms_estacionamiento.exception.ApiException;

@Component
public class DominioClient {

    private final RestTemplate restTemplate;
    private final String userServiceUrl;
    private final String vehicleServiceUrl;
    private final String internalToken;

    public DominioClient(RestTemplate restTemplate,
            @Value("${sicae.user-service-url}") String userServiceUrl,
            @Value("${sicae.vehicle-service-url}") String vehicleServiceUrl,
            @Value("${sicae.internal-token}") String internalToken) {
        this.restTemplate = restTemplate;
        this.userServiceUrl = userServiceUrl;
        this.vehicleServiceUrl = vehicleServiceUrl;
        this.internalToken = internalToken;
    }

    public UsuarioDTO obtenerUsuarioPorClave(String claveUsuario) {
        String clave = UriUtils.encodePathSegment(claveUsuario, java.nio.charset.StandardCharsets.UTF_8);
        return get(userServiceUrl + "/internal/users/by-key/" + clave, UsuarioDTO.class, "No fue posible validar el usuario");
    }

    public VehiculoDTO obtenerVehiculoPorPlaca(String placa) {
        String placaCodificada = UriUtils.encodePathSegment(placa, java.nio.charset.StandardCharsets.UTF_8);
        return get(vehicleServiceUrl + "/internal/vehicles/by-plate/" + placaCodificada,
                VehiculoDTO.class,
                "No fue posible validar el vehiculo");
    }

    private <T> T get(String url, Class<T> responseType, String mensaje) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Internal-Token", internalToken);
        try {
            return restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), responseType).getBody();
        } catch (HttpStatusCodeException ex) {
            throw new ApiException(HttpStatus.valueOf(ex.getStatusCode().value()), obtenerMensaje(ex, mensaje));
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, mensaje);
        }
    }

    private String obtenerMensaje(HttpStatusCodeException ex, String fallback) {
        try {
            Map<?, ?> body = ex.getResponseBodyAs(Map.class);
            Object mensaje = body == null ? null : body.get("mensaje");
            return mensaje == null ? fallback : String.valueOf(mensaje);
        } catch (Exception ignored) {
            return fallback;
        }
    }
}
