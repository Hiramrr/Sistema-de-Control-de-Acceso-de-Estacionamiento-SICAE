package mx.uv.sicae.user.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import mx.uv.sicae.user.dto.ChangeStatusRequest;
import mx.uv.sicae.user.dto.RegisterUserRequest;
import mx.uv.sicae.user.dto.UpdateUserRequest;
import mx.uv.sicae.user.dto.UserProfileResponse;
import mx.uv.sicae.user.model.User;
import mx.uv.sicae.user.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {
  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  @PostMapping("/api/users")
  public Map<String, Object> register(@RequestBody RegisterUserRequest request, HttpServletRequest httpRequest) {
    User user = userService.register(request, (Integer) httpRequest.getAttribute("idRol"));
    Map<String, Object> response = new LinkedHashMap<>();
    response.put("mensaje", "Usuario registrado correctamente");
    response.put("usuario", UserProfileResponse.from(user));
    return response;
  }

  @PutMapping("/api/users/{idUsuario}")
  public Map<String, Object> update(@PathVariable Integer idUsuario, @RequestBody UpdateUserRequest request) {
    User user = userService.update(idUsuario, request);
    Map<String, Object> response = new LinkedHashMap<>();
    response.put("mensaje", "Usuario actualizado correctamente");
    response.put("usuario", UserProfileResponse.from(user));
    return response;
  }

  @GetMapping("/api/users/{idUsuario}")
  public UserProfileResponse profile(@PathVariable Integer idUsuario) {
    return UserProfileResponse.from(userService.findById(idUsuario));
  }

  @PatchMapping("/api/users/{idUsuario}/status")
  public Map<String, Object> changeStatus(
      @PathVariable Integer idUsuario,
      @RequestBody ChangeStatusRequest request,
      HttpServletRequest httpRequest) {
    User user = userService.changeStatus(idUsuario, request.activo(), (Integer) httpRequest.getAttribute("idRol"));
    Map<String, Object> response = new LinkedHashMap<>();
    response.put("mensaje", "Estatus de usuario actualizado correctamente");
    response.put("usuario", UserProfileResponse.from(user));
    return response;
  }
}
