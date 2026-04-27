package ar.utn.ba.ddsi.autenticacion.utils;

import ar.utn.ba.ddsi.autenticacion.models.entities.usuarios.Permiso;
import ar.utn.ba.ddsi.autenticacion.models.entities.usuarios.Rol;
import io.jsonwebtoken.*;
import org.springframework.core.io.ClassPathResource;
import lombok.Getter;

import java.util.Date;
import java.util.List;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

public class JwtUtil {
    @Getter
    private static final PrivateKey key;

    static {
        try {
            key = cargarClaveCifradaPrivada("config/jwt-private-key.pem");
        } catch (Exception e) {
            throw new RuntimeException("Error al cargar la clave privada de cifrado", e);
        }
    }

    private static final long ACCESS_TOKEN_VALIDITY = 15 * 60 * 1000; // 15 min // NOTE: 1 minuto para probar
    private static final long REFRESH_TOKEN_VALIDITY = 7 * 24 * 60 * 60 * 1000; // 7 días

    public static PrivateKey cargarClaveCifradaPrivada(String ruta) throws Exception {
        ClassPathResource resource = new ClassPathResource(ruta);
        try (InputStream is = resource.getInputStream()) {
            String keyStr = new String(is.readAllBytes(), StandardCharsets.UTF_8)
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s+", "");
            byte[] keyBytes = Base64.getDecoder().decode(keyStr);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            return kf.generatePrivate(spec);
        }
    }

    /*
    public static String generarAccessToken(String username, Rol rol, List<Permiso> permisos) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuer("backend")
                .setExpiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_VALIDITY))
                .claim("rol", rol.name())
                .claim("permisos", permisos.stream().map(Enum::name).toList())
                .signWith(key)
                .compact();
    }

    public static String generarRefreshToken(String username, Rol rol, List<Permiso> permisos) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuer("backend")
                .setExpiration(new Date(System.currentTimeMillis() + REFRESH_TOKEN_VALIDITY))
                .claim("type", "refresh") // Diferenciamos refresh del access
                .claim("rol", rol.name())
                .claim("permisos", permisos.stream().map(Enum::name).toList())
                .signWith(key)
                .compact();
    }
    */
    // En JwtUtil.java

    // Genera el Access Token (Vigencia corta: 15 min)
    public static String generarAccessToken(String username, Long id, Rol rol, List<Permiso> permisos) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuer("backend")
                .setExpiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_VALIDITY))
                .claim("id", id)
                .claim("rol", rol.name())
                .claim("permisos", permisos.stream().map(Enum::name).toList())
                .signWith(key)
                .compact();
    }

    // Genera el Refresh Token (Vigencia larga: 7 días)
    public static String generarRefreshToken(String username, Long id, Rol rol, List<Permiso> permisos) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuer("backend")
                .setExpiration(new Date(System.currentTimeMillis() + REFRESH_TOKEN_VALIDITY))
                .claim("type", "refresh") // Marca para diferenciarlo
                .claim("id", id)          // Agregado
                .claim("rol", rol.name()) // Agregado (Soluciona el NullPointerException)
                .claim("permisos", permisos.stream().map(Enum::name).toList()) // Agregado
                .signWith(key)
                .compact();
    }

    public static String validarToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public static Claims obtenerClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
