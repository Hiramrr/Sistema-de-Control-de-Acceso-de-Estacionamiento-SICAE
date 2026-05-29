package mx.uv.sicae.auth.dto;

import java.time.Instant;

public record LoginResponse(
    String token,
    String tokenType,
    Instant expiresAt,
    UserAuthData usuario) {
}
