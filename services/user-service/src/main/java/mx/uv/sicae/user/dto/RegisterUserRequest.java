package mx.uv.sicae.user.dto;

public record RegisterUserRequest(
    Integer idRol,
    Integer idTipoUsuario,
    Integer idProgramaEducativo,
    String nombre,
    String apellidoPaterno,
    String apellidoMaterno,
    String usuario,
    String contrasena,
    String correo,
    String telefono) {
}
