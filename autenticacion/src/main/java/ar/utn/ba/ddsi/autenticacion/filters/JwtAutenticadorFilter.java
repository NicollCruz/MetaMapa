package ar.utn.ba.ddsi.autenticacion.filters;

import ar.utn.ba.ddsi.autenticacion.utils.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import io.jsonwebtoken.Claims;
import java.util.ArrayList;
import java.util.List;

public class JwtAutenticadorFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                Claims claims = JwtUtil.obtenerClaims(token);
                String username = claims.getSubject();

                List<SimpleGrantedAuthority> authorities = new ArrayList<>();

                String rol = claims.get("rol", String.class);
                if (rol != null) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + rol));
                }

                @SuppressWarnings("unchecked")
                List<String> permisos = claims.get("permisos", List.class);
                if (permisos != null) {
                    for (String permiso : permisos) {
                        authorities.add(new SimpleGrantedAuthority(permiso));
                    }
                }

                var auth = new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        authorities
                );
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (Exception exception){
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido");
                return;
            }
        } else {
            System.out.println("No hay token de autorización");
        }

        filterChain.doFilter(request, response);
    }

    // DESCOMENTA Y AJUSTA ESTE MÉTODO
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();

        // Ajusta estas rutas según cómo tengas configurado tu Controller y tu application.properties
        // Si tu context-path es /api, las rutas serán /api/auth/...
        // Si no tienes context-path, serán /auth/...

        return path.startsWith("/api/auth/login") ||
                path.startsWith("/api/auth/registrarse") ||
                path.startsWith("/api/auth/refresh");
    }

    /*
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // No aplicar el filtro JWT solo a los endpoints públicos de autenticación
        return path.equals("/api/auth") || path.equals("/api/auth/refresh") || path.equals("/api/auth/usuarios");
    }

     */
}
