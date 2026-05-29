package uv.listi.ms_estacionamiento.dto;

import java.time.OffsetDateTime;

public record SalidaRequest(String claveUsuario, String placa, OffsetDateTime tiempoSalida) {
}
