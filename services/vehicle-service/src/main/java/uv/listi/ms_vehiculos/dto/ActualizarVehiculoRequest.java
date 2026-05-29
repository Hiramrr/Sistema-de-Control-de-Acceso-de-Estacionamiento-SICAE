package uv.listi.ms_vehiculos.dto;

public record ActualizarVehiculoRequest(
        Integer idModelo,
        String placa,
        String color,
        Integer anio,
        String descripcion) {
}
