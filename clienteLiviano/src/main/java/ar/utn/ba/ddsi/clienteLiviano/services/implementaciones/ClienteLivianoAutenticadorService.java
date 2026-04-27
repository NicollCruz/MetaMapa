package ar.utn.ba.ddsi.clienteLiviano.services.implementaciones;

import ar.utn.ba.ddsi.clienteLiviano.dto.UsuarioDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.UsuarioInputDTOAuth;
import ar.utn.ba.ddsi.clienteLiviano.exceptionHandler.ServiceException;
import ar.utn.ba.ddsi.clienteLiviano.exceptionHandler.UserAlreadyExistException;
import ar.utn.ba.ddsi.clienteLiviano.services.IClienteLivianoAutenticadorService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class ClienteLivianoAutenticadorService implements IClienteLivianoAutenticadorService {

    private final WebClient webClientAutenticador;

    public ClienteLivianoAutenticadorService(WebClient.Builder webClientBuilder,
                                 @Value("${backend.auth.service.url}") String clienteUrl){
        this.webClientAutenticador = webClientBuilder
                .baseUrl(clienteUrl + "/auth")
                // Agregamos este filtro para loguear
                .filter((request, next) -> {
                    System.out.println(">>> URL SALIENTE: " + request.url());
                    return next.exchange(request);
                })
                .build();
    }

    @Override
    public UsuarioInputDTOAuth crearUsuario(UsuarioDTO usuario) {
        try {
            return webClientAutenticador.post()
                    .uri("/usuarios")
                    .bodyValue(usuario)
                    .retrieve()
                    .bodyToMono(UsuarioInputDTOAuth.class)
                    .block();
        } catch (WebClientResponseException e) {
            System.out.println(e.getStatusCode().value());
            if (e.getStatusCode().value() == 409) {
                throw new UserAlreadyExistException("El nombre de usuario ya está en uso.");
            }
            throw new ServiceException("Error al crear usuario: " + e.getStatusCode());
        } catch (Exception e) {
            throw new ServiceException("Error de conexión: " + e.getMessage());
        }
    }
}
