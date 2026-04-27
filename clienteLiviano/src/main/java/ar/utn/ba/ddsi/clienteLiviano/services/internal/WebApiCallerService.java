package ar.utn.ba.ddsi.clienteLiviano.services.internal;

import ar.utn.ba.ddsi.clienteLiviano.dto.AuthResponseDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.RefreshTokenDTO;
import ar.utn.ba.ddsi.clienteLiviano.exceptionHandler.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/**
 * Servicio genérico para hacer llamadas HTTP con manejo automático de tokens
 */
@Service
public class WebApiCallerService {

    private final WebClient webClient;
    private final String authServiceUrl;

    public WebApiCallerService(@Value("${backend.auth.service.url}") String authServiceUrl) {
        this.webClient = WebClient.builder().build();
        this.authServiceUrl = authServiceUrl;
    }

    /**
     * Ejecuta una llamada al API con manejo automático de refresh token
     * @param apiCall función que ejecuta la llamada al API
     * @return resultado de la llamada al API
     */
    public <T> T executeWithTokenRetry(ApiCall<T> apiCall) {
        String accessToken = getAccessTokenFromSession();
        String refreshToken = getRefreshTokenFromSession();

        if (accessToken == null) {
            throw new RuntimeException("No hay token de acceso disponible");
        }

        try {
            // Primer intento con el token actual
            return apiCall.execute(accessToken);
        } catch (WebClientResponseException e) {
            System.err.println("!!! ERROR DEL SERVIDOR DETECTADO !!!");
            System.err.println("Status: " + e.getStatusCode());
            System.err.println("Cuerpo del error (LO IMPORTANTE): " + e.getResponseBodyAsString());
            if ((e.getStatusCode() == HttpStatus.UNAUTHORIZED || e.getStatusCode() == HttpStatus.FORBIDDEN) && refreshToken != null) {

                try {
                    // Token expirado, intentar refresh
                    AuthResponseDTO newTokens = refreshToken(refreshToken);

                    // Segundo intento con el nuevo token
                    return apiCall.execute(newTokens.getAccessToken());
                } catch (Exception refreshError) {
                    refreshError.printStackTrace();
                    throw new RuntimeException("Error al refrescar token y reintentar: " + refreshError.getMessage(), refreshError);
                }
            }
            if(e.getStatusCode() == HttpStatus.NOT_FOUND){
                throw new NotFoundException(e.getMessage());
            }
            throw new RuntimeException("Error en llamada al API: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error de conexión con el servicio: " + e.getMessage(), e);
        }
    }

    /**
     * Ejecuta una llamada HTTP GET
     */
    public <T> T get(String url, Class<T> responseType) {
        return executeWithTokenRetry(accessToken ->
                webClient
                        .get()
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    /**
     * Ejecuta una llamada HTTP GET que retorna una lista
     */
    public <T> java.util.List<T> getList(String url, Class<T> responseType) {
        return executeWithTokenRetry(accessToken ->
                webClient
                        .get()
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .retrieve()
                        .bodyToFlux(responseType)
                        .collectList()
                        .block()
        );
    }

    /**
     * Ejecuta una llamada HTTP GET con un token específico (sin usar sesión)
     */
    public <T> T getWithAuth(String url, String accessToken, Class<T> responseType) {
        try {
            return webClient
                    .get()
                    .uri(url)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .bodyToMono(responseType)
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Error en llamada al API: " + e.getMessage(), e);
        }
    }

    /**
     * Ejecuta una llamada HTTP POST
     */
    public <T> T post(String url, Object body, Class<T> responseType) {
        return executeWithTokenRetry(accessToken ->
                webClient
                        .post()
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .bodyValue(body)
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    /**
     * Ejecuta una llamada HTTP PUT
     */
    public <T> T put(String url, Object body, Class<T> responseType) {
        return executeWithTokenRetry(accessToken ->
                webClient
                        .put()
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .bodyValue(body)
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    /**
     * Ejecuta una llamada HTTP DELETE
     */
    public void delete(String url) {
        executeWithTokenRetry(accessToken -> {
            webClient
                    .delete()
                    .uri(url)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
            return null;
        });
    }

    /**
     * Ejecuta una llamada HTTP PATCH
     * Útil para actualizaciones parciales de recursos
     */
    public <T> T patch(String url, Object body, Class<T> responseType) {
        return executeWithTokenRetry(accessToken ->
                webClient
                        .patch() // <--- Aquí usamos el verbo PATCH
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .bodyValue(body)
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    /**
     * Refresca el access token usando el refresh token
     */
    private AuthResponseDTO refreshToken(String refreshToken) {
        try {
            RefreshTokenDTO refreshRequest = RefreshTokenDTO.builder()
                    .refreshToken(refreshToken)
                    .build();

            AuthResponseDTO response = webClient
                    .post()
                    .uri(authServiceUrl + "/auth/refresh")
                    .bodyValue(refreshRequest)
                    .retrieve()
                    .bodyToMono(AuthResponseDTO.class)
                    .block();

            // Actualizar tokens en sesión
            updateTokensInSession(response.getAccessToken(), response.getRefreshToken());
            return response;
        } catch (Exception e) {
            throw new RuntimeException("Error al refrescar token: " + e.getMessage(), e);
        }
    }

    // --- GET con variables ---
    public <T> T get(String url, Class<T> responseType, Object... uriVariables) {
        return executeWithTokenRetry(accessToken ->
                webClient
                        .get()
                        .uri(url, uriVariables) // <--- Aquí Spring hace la magia de reemplazo
                        .header("Authorization", "Bearer " + accessToken)
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    // --- GET LIST con variables ---
    public <T> java.util.List<T> getList(String url, Class<T> responseType, Object... uriVariables) {
        return executeWithTokenRetry(accessToken ->
                webClient
                        .get()
                        .uri(url, uriVariables)
                        .header("Authorization", "Bearer " + accessToken)
                        .retrieve()
                        .bodyToFlux(responseType)
                        .collectList()
                        .block()
        );
    }

    // --- DELETE con variables ---
    public void delete(String url, Object... uriVariables) {
        executeWithTokenRetry(accessToken -> {
            webClient
                    .delete()
                    .uri(url, uriVariables)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
            System.out.println("La url es la siguiente: " + url);
            return null;
        });
    }

    // También puedes agregarlo a POST, PUT y PATCH si usas IDs en la URL
    // Ejemplo: /usuarios/{id}/activar
    public <T> T post(String url, Object body, Class<T> responseType, Object... uriVariables) {
        return executeWithTokenRetry(accessToken ->
                webClient
                        .post()
                        .uri(url, uriVariables)
                        .header("Authorization", "Bearer " + accessToken)
                        .bodyValue(body)
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    public <T> T put(String url, Object body, Class<T> responseType, Object... uriVariables) {
        return executeWithTokenRetry(accessToken ->
                webClient
                        .put()
                        .uri(url, uriVariables) // <--- Reemplazo de variables {id}
                        .header("Authorization", "Bearer " + accessToken)
                        .bodyValue(body)
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    public <T> T patch(String url, Object body, Class<T> responseType, Object... uriVariables) {
        return executeWithTokenRetry(accessToken ->
                webClient
                        .patch()
                        .uri(url, uriVariables) // <--- Aquí Spring reemplaza el {id}
                        .header("Authorization", "Bearer " + accessToken)
                        .bodyValue(body)
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    /**
     * Obtiene el access token de la sesión
     */
    private String getAccessTokenFromSession() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = attributes.getRequest();
        return (String) request.getSession().getAttribute("accessToken");
    }

    /**
     * Obtiene el refresh token de la sesión
     */
    private String getRefreshTokenFromSession() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = attributes.getRequest();
        return (String) request.getSession().getAttribute("refreshToken");
    }

    /**
     * Actualiza los tokens en la sesión
     */
    private void updateTokensInSession(String accessToken, String refreshToken) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = attributes.getRequest();

        request.getSession().setAttribute("accessToken", accessToken);
        request.getSession().setAttribute("refreshToken", refreshToken);
    }

    /**
     * Interfaz funcional para ejecutar llamadas al API con token
     */
    @FunctionalInterface
    public interface ApiCall<T> {
        T execute(String accessToken) throws Exception;
    }

    // --- GET con ParameterizedTypeReference (SIN variables) ---
    public <T> T get(String url, ParameterizedTypeReference<T> responseType) {
        return executeWithTokenRetry(accessToken ->
                webClient
                        .get()
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .retrieve()
                        .bodyToMono(responseType) // WebClient acepta esto nativamente
                        .block()
        );
    }

    // --- GET con ParameterizedTypeReference (CON variables) ---
    public <T> T get(String url, ParameterizedTypeReference<T> responseType, Object... uriVariables) {
        return executeWithTokenRetry(accessToken ->
                webClient
                        .get()
                        .uri(url, uriVariables)
                        .header("Authorization", "Bearer " + accessToken)
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    public <T> T getPublic(String url, ParameterizedTypeReference<T> responseType) {
        try {
            return webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(responseType) // WebClient sabe manejar esto perfectamente
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Error en llamada GET pública (con tipos genéricos): " + e.getMessage());
        }
    }

    public <T> T getPublic(String url, ParameterizedTypeReference<T> responseType, Object... uriVariables) {
        try {
            return webClient.get()
                    .uri(url, uriVariables)
                    .retrieve()
                    .bodyToMono(responseType) // WebClient sabe manejar esto perfectamente
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Error en llamada GET pública (con tipos genéricos): " + e.getMessage());
        }
    }

    public <T> T getPublic(String url, Class<T> responseType, Object... uriVariables) {
        try {
            return webClient.get().uri(url, uriVariables).retrieve().bodyToMono(responseType).block();
        } catch (Exception e) {
            throw new RuntimeException("Error en llamada GET pública: " + e.getMessage());
        }
    }

    /**
     * Ejecuta una llamada HTTP GET para una lista de elementos públicos
     */
    public <T> java.util.List<T> getListPublic(String url, Class<T> responseType) {
        try {
            return webClient.get().uri(url).retrieve().bodyToFlux(responseType).collectList().block();
        } catch (Exception e) {
            throw new RuntimeException("Error en llamada GET LIST pública: " + e.getMessage());
        }
    }

    public <T> java.util.List<T> getListPublic(String url, Class<T> responseType, Object... uriVariables) {
        try {
            return webClient.get().uri(url, uriVariables).retrieve().bodyToFlux(responseType).collectList().block();
        } catch (Exception e) {
            throw new RuntimeException("Error en llamada GET LIST pública: " + e.getMessage());
        }
    }

    /**
     * Ejecuta una llamada HTTP POST pública (ej: registro de usuario o contacto)
     */
    public <T> T postPublic(String url, Object body, Class<T> responseType) {
        try {
            return webClient.post().uri(url).bodyValue(body).retrieve().bodyToMono(responseType).block();
        } catch (Exception e) {
            throw new RuntimeException("Error en llamada POST pública: " + e.getMessage());
        }
    }

    public <T> T postPublic(String url, Object body, Class<T> responseType, Object... uriVariables) {
        try {
            return webClient.post().uri(url, uriVariables).bodyValue(body).retrieve().bodyToMono(responseType).block();
        } catch (Exception e) {
            throw new RuntimeException("Error en llamada POST pública: " + e.getMessage());
        }
    }
}