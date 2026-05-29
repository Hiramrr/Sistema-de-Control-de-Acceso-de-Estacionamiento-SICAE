package mx.uv.sicae.auth.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.SecretKey;
import mx.uv.sicae.auth.dto.UserAuthData;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtTokenService {
  private final String secret;
  private final long expirationMinutes;

  public JwtTokenService(
      @Value("${sicae.jwt.secret}") String secret,
      @Value("${sicae.jwt.expiration-minutes}") long expirationMinutes) {
    this.secret = secret;
    this.expirationMinutes = expirationMinutes;
  }

  public String createToken(UserAuthData user) {
    Instant now = Instant.now();
    Instant expiresAt = expiresAt(now);
    Map<String, Object> claims = new LinkedHashMap<>();
    claims.put("idUsuario", user.idUsuario());
    claims.put("idRol", user.idRol());
    claims.put("rol", user.rol());
    claims.put("usuario", user.usuario());
    claims.put("nombreCompleto", user.nombreCompleto());
    claims.put("idTipoUsuario", user.idTipoUsuario());
    claims.put("tipoUsuario", user.tipoUsuario());
    claims.put("claveUsuario", user.claveUsuario());

    return Jwts.builder()
        .subject(user.usuario())
        .claims(claims)
        .issuedAt(Date.from(now))
        .expiration(Date.from(expiresAt))
        .signWith(key())
        .compact();
  }

  public Instant expiresAt() {
    return expiresAt(Instant.now());
  }

  private Instant expiresAt(Instant now) {
    return now.plusSeconds(expirationMinutes * 60);
  }

  private SecretKey key() {
    return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }
}
