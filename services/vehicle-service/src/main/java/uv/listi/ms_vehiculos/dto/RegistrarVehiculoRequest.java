package uv.listi.ms_vehiculos.dto;

public record RegistrarVehiculoRequest(
        Integer idUsuario,
        Integer idModelo,
        String placa,
        String color,
        Integer anio,
        String descripcion) {
}
