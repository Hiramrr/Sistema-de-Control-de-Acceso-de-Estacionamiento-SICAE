package uv.listi.ms_estacionamiento.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EntradaResponse(
        Integer idMovimiento,
        LocalDateTime tiempoEntrada,
        String espacioAsignado,
        BigDecimal tarifaHora) {
}
