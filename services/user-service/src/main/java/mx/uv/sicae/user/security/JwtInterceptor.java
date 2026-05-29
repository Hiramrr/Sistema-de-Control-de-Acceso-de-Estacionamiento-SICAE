package mx.uv.sicae.user.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {
  private final JwtService jwtService;

  public JwtInterceptor(JwtService jwtService) {
    this.jwtService = jwtService;
  }

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
      throws Exception {
    if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
      return true;
    }

    String authorization = request.getHeader("Authorization");
    if (authorization == null || !authorization.startsWith("Bearer ")) {
      unauthorized(response, "Token de autenticacion requerido");
      return false;
    }

    try {
      Claims claims = jwtService.parse(authorization.substring(7));
      request.setAttribute("idUsuario", intClaim(claims, "idUsuario"));
      request.setAttribute("idRol", intClaim(claims, "idRol"));
      request.setAttribute("usuario", claims.get("usuario", String.class));
      request.setAttribute("claveUsuario", claims.get("claveUsuario", String.class));
      return true;
    } catch (Exception ex) {
      unauthorized(response, "Token invalido o expirado");
      return false;
    }
  }

  private Integer intClaim(Claims claims, String name) {
    Object value = claims.get(name);
    if (value instanceof Number number) {
      return number.intValue();
    }
    return Integer.valueOf(String.valueOf(value));
  }

  private void unauthorized(HttpServletResponse response, String message) throws Exception {
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    response.setContentType("application/json");
    response.getWriter().write("{\"mensaje\":\"" + message + "\"}");
  }
}
