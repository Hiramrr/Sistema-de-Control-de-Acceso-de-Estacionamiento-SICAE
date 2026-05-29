package uv.listi.ms_estacionamiento.dto;

public record UsuarioDTO(
        Integer idUsuario,
        Integer idRol,
        String rol,
        String usuario,
        String nombreCompleto,
        Integer idTipoUsuario,
        String tipoUsuario,
        String claveUsuario,
        Boolean activo) {
}
