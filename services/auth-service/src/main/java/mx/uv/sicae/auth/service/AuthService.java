package mx.uv.sicae.auth.service;

import java.util.Map;
import mx.uv.sicae.auth.dto.LoginRequest;
import mx.uv.sicae.auth.dto.LoginResponse;
import mx.uv.sicae.auth.dto.UserAuthData;
import mx.uv.sicae.auth.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@Service
public class AuthService {
  private final RestTemplate restTemplate;
  private final JwtTokenService jwtTokenService;
  private final String userServiceUrl;
  private final String internalToken;

  public AuthService(
      RestTemplate restTemplate,
      JwtTokenService jwtTokenService,
      @Value("${sicae.user-service-url}") String userServiceUrl,
      @Value("${sicae.internal-token}") String internalToken) {
    this.restTemplate = restTemplate;
    this.jwtTokenService = jwtTokenService;
    this.userServiceUrl = userServiceUrl;
    this.internalToken = internalToken;
  }

  public LoginResponse login(LoginRequest request) {
    if (request == null || isBlank(request.usuario()) || isBlank(request.contrasena())) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "usuario y contrasena son obligatorios");
    }
    if (request.usuario().length() > 50 || request.contrasena().length() > 120) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "usuario o contrasena exceden el tamano permitido");
    }

    try {
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);
      headers.set("X-Internal-Token", internalToken);
      HttpEntity<Map<String, String>> entity = new HttpEntity<>(
          Map.of("usuario", request.usuario(), "contrasena", request.contrasena()), headers);

      ResponseEntity<UserAuthData> response = restTemplate.exchange(
          userServiceUrl + "/internal/authenticate",
          HttpMethod.POST,
          entity,
          UserAuthData.class);

      UserAuthData user = response.getBody();
      if (user == null || !Boolean.TRUE.equals(user.activo())) {
        throw new ApiException(HttpStatus.UNAUTHORIZED, "Usuario inactivo o inexistente");
      }
      String token = jwtTokenService.createToken(user);
      return new LoginResponse(token, "Bearer", jwtTokenService.expiresAt(), user);
    } catch (HttpStatusCodeException ex) {
      if (ex.getStatusCode().value() == 401) {
        throw new ApiException(HttpStatus.UNAUTHORIZED, "Credenciales invalidas");
      }
      throw new ApiException(HttpStatus.BAD_GATEWAY, "No fue posible validar credenciales con UserService");
    }
  }

  private boolean isBlank(String value) {
    return value == null || value.isBlank();
  }
}
