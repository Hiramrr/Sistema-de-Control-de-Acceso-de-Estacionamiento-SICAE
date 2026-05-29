package mx.uv.sicae.user.exception;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(ApiException.class)
  public ResponseEntity<Map<String, Object>> handle(ApiException ex) {
    return ResponseEntity.status(ex.status()).body(body(ex.status(), ex.getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
    return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST, "Solicitud invalida"));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<Map<String, Object>> handleUnexpected(Exception ex) {
    return ResponseEntity.internalServerError()
        .body(body(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servicio de usuarios"));
  }

  private Map<String, Object> body(HttpStatus status, String message) {
    Map<String, Object> data = new LinkedHashMap<>();
    data.put("timestamp", OffsetDateTime.now());
    data.put("status", status.value());
    data.put("mensaje", message);
    return data;
  }
}
