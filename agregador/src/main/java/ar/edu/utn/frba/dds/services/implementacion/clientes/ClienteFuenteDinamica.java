package ar.edu.utn.frba.dds.services.implementacion.clientes;


import ar.edu.utn.frba.dds.dtos.input.agregador.HechoFuenteInputDTO;
import ar.edu.utn.frba.dds.dtos.input.agregador.PageResponseDTO;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;


@Component
public class ClienteFuenteDinamica {

    private final WebClient webClient;

    public ClienteFuenteDinamica(WebClient.Builder builder) {
        this.webClient = builder.baseUrl("http://localhost:8083/fuente-dinamica").build();
    }

    //no devuelven los idOrigen que provienen de la bdd de dinamica
    public Mono<PageResponseDTO> obtenerPaginaHechos(int page, int size){
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/hechos")
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build())
                .retrieve()
                .bodyToMono(PageResponseDTO.class);

    }

    public int obtenerHechosPendientes() {
        Integer result = webClient.get()
                .uri("/hechos/pendientes")
                .retrieve()
                .bodyToMono(Integer.class)
                .block();

        return result != null ? result : 0;
    }


    public Mono<HechoFuenteInputDTO> obtenerHechoPorId(Long id) {
        return webClient.get()
                .uri("/hechos/{id}", id)
                .retrieve()
                .bodyToMono(HechoFuenteInputDTO.class);
    }
}