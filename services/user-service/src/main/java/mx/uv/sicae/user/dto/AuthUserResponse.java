package mx.uv.sicae.user.dto;

import mx.uv.sicae.user.model.User;

public record AuthUserResponse(
    Integer idUsuario,
    Integer idRol,
    String rol,
    String usuario,
    String nombreCompleto,
    Integer idTipoUsuario,
    String tipoUsuario,
    String claveUsuario,
    Boolean activo) {
  public static AuthUserResponse from(User user) {
    return new AuthUserResponse(
        user.getIdUsuario(),
        user.getIdRol(),
        user.getRol(),
        user.getUsuario(),
        user.nombreCompleto(),
        user.getIdTipoUsuario(),
        user.getTipoUsuario(),
        user.getClaveUsuario(),
        user.getActivo());
  }
}
