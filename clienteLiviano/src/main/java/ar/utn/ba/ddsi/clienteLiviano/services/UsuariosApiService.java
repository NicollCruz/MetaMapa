package ar.utn.ba.ddsi.clienteLiviano.services;

import ar.utn.ba.ddsi.clienteLiviano.dto.AuthResponseDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.RolesPermisosDTO;
import ar.utn.ba.ddsi.clienteLiviano.exceptionHandler.ServiceException;
import ar.utn.ba.ddsi.clienteLiviano.services.internal.WebApiCallerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;

@Service
public class UsuariosApiService {

    private static final Logger log = LoggerFactory.getLogger(UsuariosApiService.class);
    private final WebClient webClient;
    private final WebApiCallerService webApiCallerService;
    private final String authServiceUrl;
    private final String usuariosServiceUrl;

    @Autowired
    public UsuariosApiService(
            WebApiCallerService webApiCallerService,
            @Value("${backend.auth.service.url}") String authServiceUrl,
            @Value("${backend.auth.service.url}") String usuariosServiceUrl){
        this.webClient = WebClient.builder().build();
        this.webApiCallerService = webApiCallerService;
        this.authServiceUrl = authServiceUrl;
        this.usuariosServiceUrl = usuariosServiceUrl;
    }

    public AuthResponseDTO login(String username, String password){
        try {
            return webClient
                    .post()
                    .uri(authServiceUrl + "/auth")
                    .bodyValue(Map.of(
                            "username", username,
                            "password", password
                    ))
                    .retrieve()
                    .bodyToMono(AuthResponseDTO.class)
                    .block();
        } catch (WebClientResponseException exception){
            log.error(exception.getMessage());

            if(exception.getStatusCode() == HttpStatus.NOT_FOUND){
                return null; // Error de credenciales
            }

            throw new ServiceException("Error en el servicio de autenticación: " + exception.getMessage());
        } catch (Exception exception) {
            throw new ServiceException("Error de conexión con el servicio de autenticación: " + exception.getMessage());
        }
    }

    public RolesPermisosDTO getRolesPermisos(String accessToken){
        try {
            RolesPermisosDTO response = webApiCallerService.getWithAuth(
                    authServiceUrl + "/auth/user/roles-permisos",
                    accessToken,
                    RolesPermisosDTO.class
            );
            return response;
        } catch (Exception exception) {
            log.error(exception.getMessage());
            throw new ServiceException("Error al obtener los roles y permisos: " + exception.getMessage());
        }
    }
}
