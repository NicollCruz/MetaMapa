package ar.edu.utn.frba.dds.filters;

import ar.edu.utn.frba.dds.dinamica_entities.UsuarioPrincipal;
import ar.edu.utn.frba.dds.utils.JwtVerificador;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class JwtAutenticadorFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        System.out.println(">>> ¡ENTRÓ AL FILTRO! URL: " + request.getRequestURI());
        String authHeader = request.getHeader("Authorization");
        System.out.println(">>> Header recibido: " + authHeader); // 2. VER QUE LLEGA
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println(">>> Saliendo temprano: No hay token o está mal formado");
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        if (!JwtVerificador.verificarToken(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Token inválido o expirado");
            return;
        }

        Claims claims = JwtVerificador.obtenerClaims(token);

        // --- ZONA DE DEBUG ---
        System.out.println("================= DEBUG JWT FILTER =================");
        System.out.println("1. Usuario (Subject): " + claims.getSubject());
        System.out.println("2. Todos los datos (Claims): " + claims); // Esto imprime TODO el mapa
        System.out.println("3. ¿Viene el ID?: " + claims.get("id")); // Ojo acá, mirá si sale null o un número
        System.out.println("4. Roles detectados: " + claims.get("rol"));
        System.out.println("====================================================");

        String username = claims.getSubject();
        Long idUsuario = claims.get("id", Long.class);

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

        UsuarioPrincipal principal = new UsuarioPrincipal(idUsuario, username);

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(principal, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(auth);

        filterChain.doFilter(request, response);
    }
}
