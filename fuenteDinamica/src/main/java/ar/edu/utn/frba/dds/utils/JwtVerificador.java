package ar.edu.utn.frba.dds.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.Getter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Service
public class JwtVerificador {
    @Getter
    private static final PublicKey publicKey;

    static {
        try {
            publicKey = cargarClaveCifradaPublica("config/jwt-public-key.pem");
        } catch (Exception e) {
            throw new RuntimeException("Error al cargar la clave pública de cifrado", e);
        }
    }

    public static PublicKey cargarClaveCifradaPublica(String ruta) throws Exception {
        ClassPathResource resource = new ClassPathResource(ruta);
        try (InputStream is = resource.getInputStream()) {
            String keyStr = new String(is.readAllBytes(), StandardCharsets.UTF_8)
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s+", "");
            byte[] keyBytes = Base64.getDecoder().decode(keyStr);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            return kf.generatePublic(spec);
        }
    }

    public static boolean verificarToken(String token) {
        try {
            Jws<Claims> claims = Jwts.parserBuilder()
                    .setSigningKey(publicKey)
                    .build()
                    .parseClaimsJws(token);
            System.out.println("✅ Token válido para usuario: " + claims.getBody().getSubject());
            return true;
        } catch (JwtException e) {
            System.out.println("❌ Token inválido: " + e.getMessage());
            return false;
        }
    }

    public static Claims obtenerClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(publicKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}

