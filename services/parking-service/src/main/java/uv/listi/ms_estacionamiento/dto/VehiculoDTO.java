package uv.listi.ms_estacionamiento.dto;

public record VehiculoDTO(
        Integer idVehiculo,
        Integer idUsuario,
        Integer idModelo,
        String modelo,
        Integer idMarca,
        String marca,
        String placa,
        String color,
        Integer anio,
        String descripcion,
        Boolean activo) {
}
