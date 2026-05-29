package mx.uv.sicae.user.dto;

import java.time.OffsetDateTime;
import mx.uv.sicae.user.model.User;

public record UserProfileResponse(
    Integer idUsuario,
    Integer idRol,
    String rol,
    Integer idTipoUsuario,
    String tipoUsuario,
    Integer idProgramaEducativo,
    String programaEducativo,
    String nombre,
    String apellidoPaterno,
    String apellidoMaterno,
    String nombreCompleto,
    String usuario,
    String correo,
    String telefono,
    Boolean activo,
    String claveUsuario,
    OffsetDateTime creadoEn,
    OffsetDateTime actualizadoEn) {
  public static UserProfileResponse from(User user) {
    return new UserProfileResponse(
        user.getIdUsuario(),
        user.getIdRol(),
        user.getRol(),
        user.getIdTipoUsuario(),
        user.getTipoUsuario(),
        user.getIdProgramaEducativo(),
        user.getProgramaEducativo(),
        user.getNombre(),
        user.getApellidoPaterno(),
        user.getApellidoMaterno(),
        user.nombreCompleto(),
        user.getUsuario(),
        user.getCorreo(),
        user.getTelefono(),
        user.getActivo(),
        user.getClaveUsuario(),
        user.getCreadoEn(),
        user.getActualizadoEn());
  }
}
