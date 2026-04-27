package ar.utn.ba.ddsi.clienteLiviano.providers;

import ar.utn.ba.ddsi.clienteLiviano.dto.AuthResponseDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.RolesPermisosDTO;
import ar.utn.ba.ddsi.clienteLiviano.services.UsuariosApiService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class CustomAuthProvider implements AuthenticationProvider {

    private static final Logger log = LoggerFactory.getLogger(CustomAuthProvider.class);
    private final UsuariosApiService externalAuthService;

    public CustomAuthProvider(UsuariosApiService externalAuthService) {
        this.externalAuthService = externalAuthService;
    }

    // Cuando se hace el post del login SpringSecurity llama a este metodo
    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        String password = authentication.getCredentials().toString();

        try{
            AuthResponseDTO authResponse = externalAuthService.login(username, password); // Post al back para la autenticacion

            if(authResponse == null){
                throw new BadCredentialsException("Usuario o contraseña inválidos");
            }

            log.info("Usuario logueado! Configurando variables de sesión");
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes(); // Spring Boot identifica al usuario a traves de la cookie
            HttpServletRequest request = attributes.getRequest();

            request.getSession().setAttribute("username", username);
            request.getSession().setAttribute("idUsuario", authResponse.getId());
            request.getSession().setAttribute("accessToken", authResponse.getAccessToken());
            request.getSession().setAttribute("refreshToken", authResponse.getRefreshToken());

            log.info("Buscando roles y permisos del usuario");
            RolesPermisosDTO rolesPermisos = externalAuthService.getRolesPermisos(authResponse.getAccessToken());

            log.info("Cargando roles y permisos del usuario en sesión");
            request.getSession().setAttribute("rol", rolesPermisos.getRol());
            request.getSession().setAttribute("permisos", rolesPermisos.getPermisos());

            List<GrantedAuthority> authorities = new ArrayList<>();
            rolesPermisos.getPermisos().forEach(permiso -> {
                authorities.add(new SimpleGrantedAuthority(permiso.name()));
            });
            authorities.add(new SimpleGrantedAuthority("ROLE_" + rolesPermisos.getRol().name()));

            return new UsernamePasswordAuthenticationToken(username, password, authorities);
        } catch (RuntimeException exception) {
            throw new BadCredentialsException("Error en el sistema de autenticación: " + exception.getMessage());
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }

}
