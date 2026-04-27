package ar.utn.ba.ddsi.autenticacion.controllers;

import ar.utn.ba.ddsi.autenticacion.exceptions.NotFoundException;
import ar.utn.ba.ddsi.autenticacion.dtos.AuthResponseDTO;
import ar.utn.ba.ddsi.autenticacion.dtos.RefreshRequest;
import ar.utn.ba.ddsi.autenticacion.dtos.TokenResponse;
import ar.utn.ba.ddsi.autenticacion.dtos.UsuarioRolesPermisosDTO;
import ar.utn.ba.ddsi.autenticacion.models.entities.Usuario;
import ar.utn.ba.ddsi.autenticacion.models.entities.usuarios.Permiso;
import ar.utn.ba.ddsi.autenticacion.models.entities.usuarios.Rol;
import ar.utn.ba.ddsi.autenticacion.services.LoginService;
import ar.utn.ba.ddsi.autenticacion.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final LoginService loginService;

    @PostMapping // A este endpoint le pega el front cuando hace login
    public ResponseEntity<AuthResponseDTO> loginApi(@RequestBody Map<String, String> credentials) {
        try {
            String username = credentials.get("username");
            String password = credentials.get("password");

            // Validación básica de credenciales
            if (username == null || username.trim().isEmpty() ||
                    password == null || password.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            /*
            // Autenticar usuario usando el LoginService
            Usuario usuario = loginService.autenticarUsuario(username, password);

            Rol rol = usuario.getRol();
            List<Permiso> permisos = usuario.getPermisos();

            // Generar tokens
            String accessToken = loginService.generarAccessToken(username, rol, permisos);
            String refreshToken = loginService.generarRefreshToken(username, rol, permisos);

             */

            // En AuthController.java - método loginApi

            // ... autenticación ...
            Usuario usuario = loginService.autenticarUsuario(username, password);

            Rol rol = usuario.getRol();
            List<Permiso> permisos = usuario.getPermisos();
            Long idUsuario = usuario.getIdentificador(); // <--- OBTENEMOS EL ID

            // Pasamos el ID a la generación de tokens
            String accessToken = loginService.generarAccessToken(username, idUsuario, rol, permisos);
            String refreshToken = loginService.generarRefreshToken(username, idUsuario, rol, permisos);

            // ... retorno de respuesta

            AuthResponseDTO response = AuthResponseDTO.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .id(idUsuario)
                    .build();

            log.info("El usuario {} está logueado. El token generado es {}", username, accessToken);

            return ResponseEntity.ok(response);
        } catch (NotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody RefreshRequest request) {
        try {
            String refreshToken = request.getRefreshToken();

            // NOTA: No hace falta llamar a validarToken() explícitamente.
            // parseClaimsJws() ya lanza una excepción si el token está expirado o la firma está mal.

            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(JwtUtil.getKey())
                    .build()
                    .parseClaimsJws(refreshToken)
                    .getBody();

            // 1. Validamos que sea un Refresh Token
            if (!"refresh".equals(claims.get("type"))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            // 2. Extraemos los datos, INCLUYENDO EL ID
            String username = claims.getSubject();
            Rol rol = Rol.valueOf(claims.get("rol", String.class));

            // IMPORTANTE: Aquí recuperamos el ID que guardamos en el login
            Long idUsuario = claims.get("id", Long.class);

            @SuppressWarnings("unchecked")
            List<String> permisosStr = (List<String>) claims.get("permisos");
            List<Permiso> permisos = permisosStr.stream()
                    .map(Permiso::valueOf)
                    .toList();

            // 3. Generamos el nuevo Access Token pasando el ID recuperado
            // (Asegúrate de haber actualizado la firma de este método en JwtUtil como hablamos antes)
            String newAccessToken = JwtUtil.generarAccessToken(username, idUsuario, rol, permisos);

            // Retornamos el nuevo access token y el mismo refresh token (rotación desactivada por ahora)
            TokenResponse response = new TokenResponse(newAccessToken, refreshToken);

            return ResponseEntity.ok(response);

        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            log.warn("Intento de refresh con token expirado");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build(); // 401 es más correcto que 400 aquí
        } catch (Exception e) {
            log.error("Error al refrescar token", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/user/roles-permisos")
    public ResponseEntity<UsuarioRolesPermisosDTO> getUserRolesAndPermissions(Authentication authentication) {
        try {
            String username = authentication.getName();
            UsuarioRolesPermisosDTO response = loginService.obtenerRolesYPermisosUsuario(username);
            return ResponseEntity.ok(response);
        } catch (NotFoundException e) {
            log.error("Usuario no encontrado", e);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error al obtener roles y permisos del usuario", e);
            return ResponseEntity.badRequest().build();
        }
    }
}