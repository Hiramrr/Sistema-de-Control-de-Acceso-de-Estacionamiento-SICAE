package uv.listi.ms_estacionamiento.exception;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, Object>> controlar(ApiException ex) {
        return ResponseEntity.status(ex.getStatus()).body(respuesta(ex.getStatus(), ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> controlarError(Exception ex) {
        return ResponseEntity.internalServerError()
                .body(respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servicio de estacionamiento"));
    }

    private Map<String, Object> respuesta(HttpStatus status, String mensaje) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("timestamp", OffsetDateTime.now());
        datos.put("status", status.value());
        datos.put("mensaje", mensaje);
        return datos;
    }
}
