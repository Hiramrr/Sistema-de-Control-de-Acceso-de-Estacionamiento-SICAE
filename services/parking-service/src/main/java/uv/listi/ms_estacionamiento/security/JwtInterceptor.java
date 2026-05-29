package uv.listi.ms_estacionamiento.security;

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
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            responderNoAutorizado(response, "Token de autenticacion requerido");
            return false;
        }

        try {
            Claims claims = jwtService.validarToken(authorization.substring(7));
            request.setAttribute("idUsuario", convertirEntero(claims.get("idUsuario")));
            request.setAttribute("idRol", convertirEntero(claims.get("idRol")));
            request.setAttribute("claveUsuario", claims.get("claveUsuario", String.class));
            return true;
        } catch (Exception ex) {
            responderNoAutorizado(response, "Token invalido o expirado");
            return false;
        }
    }

    private Integer convertirEntero(Object valor) {
        if (valor instanceof Number numero) {
            return numero.intValue();
        }
        return Integer.valueOf(String.valueOf(valor));
    }

    private void responderNoAutorizado(HttpServletResponse response, String mensaje) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"mensaje\":\"" + mensaje + "\"}");
    }
}
