package ar.edu.utn.frba.dds.services.implementacion;

import ar.edu.utn.frba.dds.models.dtos.input.*;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
public class ClienteMetaMapa {
    private final WebClient webClient;

    public ClienteMetaMapa(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }


    // Obtener todos los hechos por parametros opcionales para filtrar
    public Mono<List<HechoMetaMapaInputDTO>> obtenerHechos(String fuente, String categoria, LocalDate fechaReporteDesde, LocalDate fechaReporteHasta, LocalDate fechaAcontecimientoDesde, LocalDate fechaAcontecimientoHasta, String ubicacion) {
        String baseUrl = fuente;

        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path(baseUrl + "/hechos")
                        .queryParamIfPresent("categoria", Optional.ofNullable(categoria))
                        .queryParamIfPresent("fecha_reporte_desde", Optional.ofNullable(fechaReporteDesde))
                        .queryParamIfPresent("fecha_reporte_hasta", Optional.ofNullable(fechaReporteHasta))
                        .queryParamIfPresent("fecha_acontecimiento_desde", Optional.ofNullable(fechaAcontecimientoDesde))
                        .queryParamIfPresent("fecha_acontecimiento_hasta", Optional.ofNullable(fechaAcontecimientoHasta))
                        .queryParamIfPresent("ubicacion", Optional.ofNullable(ubicacion))
                        .build())
                .retrieve()
                .bodyToMono(HechoMetaMapaResponseDTO.class)
                .map(HechoMetaMapaResponseDTO::getHechos);
    }

    // Obtener todas las colecciones
    public Mono<List<ColeccionMetaMapaInputDTO>> obtenerColecciones(String fuente) {
        String baseUrl = fuente;

        return webClient.get()
                .uri(baseUrl + "/colecciones")
                .retrieve()
                .bodyToMono(ColeccionMetaMapaResponseDTO.class)
                .map(ColeccionMetaMapaResponseDTO::getColecciones);
    }

    // Obtener todos los hechos asociados a una colección por parametros opcionales para filtrar
    public Mono<List<HechoMetaMapaInputDTO>> obtenerHechosPorColeccionMETA(String fuente, String identificador,
                                                                           String categoria, LocalDate fechaReporteDesde, LocalDate fechaReporteHasta,
                                                                           LocalDate fechaAcontecimientoDesde, LocalDate fechaAcontecimientoHasta, String ubicacion) {
        String baseUrl = fuente;

        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path(baseUrl + "/colecciones/" + identificador + "/hechos")
                        .queryParamIfPresent("categoria", Optional.ofNullable(categoria))
                        .queryParamIfPresent("fecha_reporte_desde", Optional.ofNullable(fechaReporteDesde))
                        .queryParamIfPresent("fecha_reporte_hasta", Optional.ofNullable(fechaReporteHasta))
                        .queryParamIfPresent("fecha_acontecimiento_desde", Optional.ofNullable(fechaAcontecimientoDesde))
                        .queryParamIfPresent("fecha_acontecimiento_hasta", Optional.ofNullable(fechaAcontecimientoHasta))
                        .queryParamIfPresent("ubicacion", Optional.ofNullable(ubicacion))
                        .build())
                .retrieve()
                .bodyToMono(HechoMetaMapaResponseDTO.class)
                .map(HechoMetaMapaResponseDTO::getHechos);
    }

    // Crear solicitud de eliminación de un hecho (cambiar el tipo de dato que devuelve)
    public Mono<Integer> crearSolicitudEliminacion(String fuente, SolicitudMetaMapaInputDTO solicitud) {
        String baseUrl = fuente;

        return webClient.post()
                .uri(baseUrl + "/solicitudes")
                .bodyValue(solicitud)
                .exchangeToMono(response -> Mono.just(response.statusCode().value()));

    }
}