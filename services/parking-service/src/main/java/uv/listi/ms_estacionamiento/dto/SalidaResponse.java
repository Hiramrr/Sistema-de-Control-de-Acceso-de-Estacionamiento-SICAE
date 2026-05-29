package uv.listi.ms_estacionamiento.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SalidaResponse(
        Integer idMovimiento,
        LocalDateTime tiempoEntrada,
        LocalDateTime tiempoSalida,
        String espacioAsignado,
        BigDecimal tarifaHora,
        Integer minutosEstacionado,
        Integer horasCobradas,
        BigDecimal costoTotal) {
}
