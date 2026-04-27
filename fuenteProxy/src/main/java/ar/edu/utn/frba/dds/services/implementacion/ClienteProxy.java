package ar.edu.utn.frba.dds.services.implementacion;

import ar.edu.utn.frba.dds.models.dtos.input.HechoProxyInputDTO;
import ar.edu.utn.frba.dds.models.dtos.input.HechoProxyResponseDTO;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class ClienteProxy {

    private final WebClient webClient;

    public ClienteProxy(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();

    }

    //para testear la conexion con la api de la catedra
    public Mono<String> login() {
        return webClient.post()
                .uri("https://api-ddsi.disilab.ar/public/api/login")
                .bodyValue(Map.of("email", "ddsi@gmail.com", "password", "ddsi2025*"))
                .retrieve()
                .bodyToMono(JsonNode.class)
                .map(json -> json.get("data").get("access_token").asText());
    }

    public Mono<List<HechoProxyInputDTO>> obtenerHechos0(String fuente) {
        String baseUrl = fuente;

        AtomicInteger contador = new AtomicInteger(1);

        return login().flatMapMany(token ->
                webClient.get()
                        .uri(baseUrl + "/desastres")
                        .header("Authorization", "Bearer " + token)
                        .retrieve()
                        .bodyToMono(HechoProxyResponseDTO.class)
                        .expand(response -> {
                            int page = contador.incrementAndGet();
                            if (response.getNext_page_url() != null && page <= 2) { // límite arbitrario
                                return webClient.get()
                                        .uri(response.getNext_page_url())
                                        .header("Authorization", "Bearer " + token)
                                        .retrieve()
                                        .bodyToMono(HechoProxyResponseDTO.class);
                            } else {
                                return Mono.empty();
                            }
                        })
                        .flatMapIterable(HechoProxyResponseDTO::getData)
        ).collectList();

    }
    public Mono<HechoProxyResponseDTO> obtenerHechos(String fuente, int page, int size) {
        String uri = fuente + "/desastres?page=" + page + "&per_page=" + size;;

        return login().flatMap(token ->
                webClient.get()
                        .uri(uri)
                        .header("Authorization", "Bearer " + token)
                        .retrieve()
                        .bodyToMono(HechoProxyResponseDTO.class)
        );
    }
    public Mono<List<HechoProxyInputDTO>> obtenerHechos1(String fuente) {
        String baseUrl = fuente;

        return login().flatMapMany(token ->
                webClient.get()
                        .uri(baseUrl + "/desastres")
                        .header("Authorization", "Bearer " + token)
                        .retrieve()
                        .bodyToMono(HechoProxyResponseDTO.class)
                        .expand(response -> {
                            String nextUrl = response.getNext_page_url();
                            if (nextUrl != null && !nextUrl.isBlank()) {
                                return webClient.get()
                                        .uri(nextUrl)
                                        .header("Authorization", "Bearer " + token)
                                        .retrieve()
                                        .bodyToMono(HechoProxyResponseDTO.class);
                            } else {
                                return Mono.empty();
                            }
                        })
                        .flatMapIterable(HechoProxyResponseDTO::getData)
        ).collectList();
    }



    //obtener hecho por id
    public Mono<HechoProxyInputDTO> obtenerHechoPorId(String fuente, Long id) {
        String baseUrl = fuente;

        return login().flatMap(token -> webClient.get()
                .uri(baseUrl + "/desastres/" + id)
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .bodyToMono(HechoProxyInputDTO.class));
    }

}