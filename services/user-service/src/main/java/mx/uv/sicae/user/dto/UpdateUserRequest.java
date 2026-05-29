package mx.uv.sicae.user.dto;

public record UpdateUserRequest(
    Integer idRol,
    Integer idTipoUsuario,
    Integer idProgramaEducativo,
    String nombre,
    String apellidoPaterno,
    String apellidoMaterno,
    String correo,
    String telefono) {
}
