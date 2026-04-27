package ar.edu.utn.frba.dds.services.implementacion.clientes;

import ar.edu.utn.frba.dds.dtos.input.agregador.ColeccionInputDTO;
import ar.edu.utn.frba.dds.dtos.input.agregador.HechoFuenteInputDTO;
import ar.edu.utn.frba.dds.dtos.input.agregador.PageResponseDTO;
import ar.edu.utn.frba.dds.dtos.input.agregador.SolicitudInputDTO;
import ar.edu.utn.frba.dds.dtos.input.fuenteProxy.ConfigurarFuenteInputDTO;
import ar.edu.utn.frba.dds.dtos.input.fuenteProxy.FuenteProxyInputDTO;
import ar.edu.utn.frba.dds.dtos.output.fuenteProxy.ApiResponse;
import ar.edu.utn.frba.dds.dtos.output.fuenteProxy.FuenteOutputDTO;
import org.springframework.core.ParameterizedTypeReference;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;

@Component
public class ClienteFuenteProxy {
    private final WebClient webClient;

    public ClienteFuenteProxy(WebClient.Builder builder) {
        this.webClient = builder.baseUrl("http://localhost:8085/fuente-proxy").build(); // Ajustá el puerto si es necesario
    }
//---------------------------------FUENTES----------------------------------------------------
//podriamos directamente hacerlo desde la api de proxy
    public Mono<ApiResponse<String>> configurarFuente(ConfigurarFuenteInputDTO config) {
        return webClient.post()
                .uri("/configuracion")
                .bodyValue(config)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<>() {
                });
    }
    public Mono<List<FuenteOutputDTO>> obtenerTodasLasFuentes() {
        return webClient.get()
                .uri("/fuentes")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<>() {
                });
    }

    public Mono<ApiResponse<Long>> agregarFuente(FuenteProxyInputDTO fuente) {
        return webClient.post()
                .uri("/fuente")
                .bodyValue(fuente)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<>() {
                });
    }
//------------------------------------------HECHOS---------------------------------------------------
    public Mono<HechoFuenteInputDTO> obtenerHechoPorId(Long id) {
        return webClient.get()
                .uri("/hechos/{id}", id)
                .retrieve()
                .bodyToMono(HechoFuenteInputDTO.class);
    }

    public Mono<PageResponseDTO> obtenerPaginaHechos(int page, int size,
                                                     String categoria,
                                                     String fechaRDesde,
                                                     String fechaRHasta,
                                                     String fechaADesde,
                                                     String fechaAHasta,
                                                     String ubicacion) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/hechos")
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .queryParamIfPresent("categoria", Optional.ofNullable(categoria))
                        .queryParamIfPresent("fechaRDesde", Optional.ofNullable(fechaRDesde))
                        .queryParamIfPresent("fechaRHasta", Optional.ofNullable(fechaRHasta))
                        .queryParamIfPresent("fechaADesde", Optional.ofNullable(fechaADesde))
                        .queryParamIfPresent("fechaAHasta", Optional.ofNullable(fechaAHasta))
                        .queryParamIfPresent("ubicacion", Optional.ofNullable(ubicacion))
                        .build())
                .retrieve()
                .bodyToMono(PageResponseDTO.class);
    }

//    public Mono<List<HechoFuenteInputDTO>> obtenerTodosLosHechos(String categoria,
//                                                                 String fechaRDesde,
//                                                                 String fechaRHasta,
//                                                                 String fechaADesde,
//                                                                 String fechaAHasta,
//                                                                 String ubicacion) {
//        int size = 50;
//
//        return obtenerPaginaHechos(0, size, categoria, fechaRDesde, fechaRHasta, fechaADesde, fechaAHasta, ubicacion)
//                .flatMapMany(firstPage -> {
//                    int totalPages = (int) firstPage.getTotalPages();
//                    return Flux.range(0, totalPages)
//                            .flatMapSequential(page -> obtenerPaginaHechos(page, size, categoria, fechaRDesde, fechaRHasta, fechaADesde, fechaAHasta, ubicacion));
//                })
//                .flatMapIterable(PageResponseDTO::getHechos)
//                .collectList();
//    }
//--------------------COLECCIONES-------------------------------------------------------------------
    public Mono<List<ColeccionInputDTO>> obtenerColecciones() {
        return webClient.get()
                .uri("/colecciones")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<>() {
                });
    }

    public Mono<List<HechoFuenteInputDTO>> obtenerHechosPorColeccion(String identificador, String categoria,
                                                                     String fechaRDesde, String fechaRHasta,
                                                                     String fechaADesde, String fechaAHasta,
                                                                     String ubicacion) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/colecciones/{id}/hechos")
                        .queryParamIfPresent("categoria", Optional.ofNullable(categoria))
                        .queryParamIfPresent("fechaRDesde", Optional.ofNullable(fechaRDesde))
                        .queryParamIfPresent("fechaRHasta", Optional.ofNullable(fechaRHasta))
                        .queryParamIfPresent("fechaADesde", Optional.ofNullable(fechaADesde))
                        .queryParamIfPresent("fechaAHasta", Optional.ofNullable(fechaAHasta))
                        .queryParamIfPresent("ubicacion", Optional.ofNullable(ubicacion))
                        .build(identificador))
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<>() {
                });
    }
//---------------------------------SOLICITUDES------------------------------
    public Mono<Integer> crearSolicitud(SolicitudInputDTO solicitud) {
        return webClient.post()
                .uri("/solicitud")
                .bodyValue(solicitud)
                .retrieve()
                .bodyToMono(Integer.class);
    }

}
