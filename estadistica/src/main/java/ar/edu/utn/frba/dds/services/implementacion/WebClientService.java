package ar.edu.utn.frba.dds.services.implementacion;

import ar.edu.utn.frba.dds.entities.dtos.input.CategoriaInputDTO;
import ar.edu.utn.frba.dds.entities.dtos.input.ColeccionInputDTO;
import ar.edu.utn.frba.dds.entities.dtos.input.HechoInputDTO;
import ar.edu.utn.frba.dds.entities.dtos.input.SolicitudInputDTO;
import ar.edu.utn.frba.dds.services.IWebClientService;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;


@Service
public class WebClientService implements IWebClientService {

    private final WebClient.Builder webClientBuilder;

    public WebClientService(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder.baseUrl("https://localhost:8080");//agregador (podria tenerlo en config)
    }

    @Override
    public Mono<List<HechoInputDTO>> obtenerHechos(String coleccionHandle) {
        WebClient webClient = webClientBuilder.build();
        return webClient.get()
                .uri("api/publico/colecciones/{coleccion_handle}/hechos", coleccionHandle)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<HechoInputDTO>>() {
                });
    }

    @Override
    public Mono<List<ColeccionInputDTO>> obtenerColecciones() {
        WebClient webClient = webClientBuilder.build();
        return webClient.get()
                .uri("api/administrativo/colecciones")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<ColeccionInputDTO>>() {
                })
                .onErrorResume(e -> {
                    System.err.println("Error obteniendo colecciones: " + e.getMessage());
                    return Mono.just(Collections.emptyList());
                });
    }

    @Override
    public Mono<List<CategoriaInputDTO>> obtenerCategorias() {
        WebClient webClient = webClientBuilder.build();
        return webClient.get()
                .uri("api//categorias")//TODO: implementar y ver en que API esta el endpoint
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<CategoriaInputDTO>>() {
                })
                .onErrorResume(e -> {
                    System.err.println("Error obteniendo categorias: " + e.getMessage());
                    return Mono.just(Collections.emptyList());
                });
    }

    @Override
    public Mono<List<SolicitudInputDTO>> obtenerSolicitudes() {
        WebClient webClient = webClientBuilder.build();
        return webClient.get()
                .uri("api/administrativo/solicitudes")//TODO: implementar en el administrativo
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<SolicitudInputDTO>>() {
                })
                .onErrorResume(e -> {
                    System.err.println("Error obteniendo categorias: " + e.getMessage());
                    return Mono.just(Collections.emptyList());
                });
    }
}