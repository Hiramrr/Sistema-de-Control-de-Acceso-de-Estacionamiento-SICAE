package mx.uv.sicae.user.controller;

import jakarta.servlet.http.HttpServletRequest;
import mx.uv.sicae.user.dto.AuthUserResponse;
import mx.uv.sicae.user.dto.InternalAuthRequest;
import mx.uv.sicae.user.exception.ApiException;
import mx.uv.sicae.user.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InternalUserController {
  private final UserService userService;
  private final String internalToken;

  public InternalUserController(UserService userService, @Value("${sicae.internal-token}") String internalToken) {
    this.userService = userService;
    this.internalToken = internalToken;
  }

  @PostMapping("/internal/authenticate")
  public AuthUserResponse authenticate(@RequestBody InternalAuthRequest request, HttpServletRequest httpRequest) {
    validateInternal(httpRequest);
    return AuthUserResponse.from(userService.authenticate(request.usuario(), request.contrasena()));
  }

  @GetMapping("/internal/users/by-key/{claveUsuario}")
  public AuthUserResponse findByClave(@PathVariable String claveUsuario, HttpServletRequest httpRequest) {
    validateInternal(httpRequest);
    return AuthUserResponse.from(userService.findByClaveUsuario(claveUsuario));
  }

  @GetMapping("/internal/users/{idUsuario}")
  public AuthUserResponse findById(@PathVariable Integer idUsuario, HttpServletRequest httpRequest) {
    validateInternal(httpRequest);
    return AuthUserResponse.from(userService.findById(idUsuario));
  }

  private void validateInternal(HttpServletRequest request) {
    String provided = request.getHeader("X-Internal-Token");
    if (provided == null || !provided.equals(internalToken)) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Token interno invalido");
    }
  }
}
