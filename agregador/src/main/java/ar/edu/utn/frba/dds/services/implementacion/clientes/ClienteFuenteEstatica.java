package ar.edu.utn.frba.dds.services.implementacion.clientes;

import ar.edu.utn.frba.dds.dtos.input.fuenteEstatica.ArchivoCSVInputDTO;
import ar.edu.utn.frba.dds.dtos.output.fuenteEstatica.ArchivoCSVOutputDTO;
import ar.edu.utn.frba.dds.dtos.input.agregador.PageResponseDTO;
import io.netty.channel.ChannelOption;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.List;

@Component
public class ClienteFuenteEstatica {

    private final WebClient webClient;

    public ClienteFuenteEstatica(WebClient.Builder builder) {
        this.webClient = builder.baseUrl("http://localhost:8084/fuente-estatica")
                .clientConnector(new ReactorClientHttpConnector(
                        HttpClient.create()
                                .responseTimeout(Duration.ofSeconds(60)) // timeout de respuesta
                                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 10000) // timeout de conexión
                ))
                .build();
    }

    public Mono<PageResponseDTO> obtenerPaginaHechos(int page, int size) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/hechos")
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build())
                .retrieve()
                .bodyToMono(PageResponseDTO.class);
    }

//    public Mono<List<HechoFuenteInputDTO>> obtenerTodosLosHechos() {
//        int size = 500;
//        return obtenerPaginaHechos(0, size)
//                .flatMapMany(firstPage -> {
//                    int totalPages = (int) firstPage.getTotalPages();
//                    return Flux.range(0, totalPages)
//                            .flatMapSequential(page -> obtenerPaginaHechos(page, size));
//                })
//                .flatMapIterable(PageResponseDTO::getHechos)
//                .collectList();
//    }

    public Mono<PageResponseDTO> obtenerHechosPorCSV(Long id, int page, int size) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/csv/hechos/{id}")
                                .queryParam("page", page)
                                .queryParam("size", size)
                                .build(id))
                .retrieve()
                .bodyToMono(PageResponseDTO.class);
    }

    public Mono<List<ArchivoCSVOutputDTO>> obtenerArchivosCSV() {
        return webClient.get()
                .uri("/csv")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<>() {
                });
    }

    public Mono<ArchivoCSVOutputDTO> obtenerArchivoCSV(Long id) {
        return webClient.get()
                .uri("/csv/{id}", id)
                .retrieve()
                .bodyToMono(ArchivoCSVOutputDTO.class);
    }

    public Mono<ArchivoCSVOutputDTO> agregarArchivoCSV(ArchivoCSVInputDTO nuevoCSV) {
        return webClient.post()
                .uri("/csv")
                .bodyValue(nuevoCSV)
                .retrieve()
                .bodyToMono(ArchivoCSVOutputDTO.class);
    }

    public Mono<Void> eliminarArchivoCSV(Long id) {
        return webClient.delete()
                .uri("/csv/{id}", id)
                .retrieve()
                .bodyToMono(Void.class);
    }
}