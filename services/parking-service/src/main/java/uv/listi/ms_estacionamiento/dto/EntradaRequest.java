package uv.listi.ms_estacionamiento.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record EntradaRequest(
        String claveUsuario,
        String placa,
        OffsetDateTime tiempoEntrada,
        BigDecimal tarifaHora,
        BigDecimal tarifa,
        Integer idEspacio) {
}
