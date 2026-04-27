package ar.edu.utn.frba.dds.services.implementacion;

import ar.edu.utn.frba.dds.entities.dtos.input.ProvinciaInputDTO;
import ar.edu.utn.frba.dds.services.IGeorefService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;


import java.time.Duration;

@Service
public class GeorefService implements IGeorefService {

    private final WebClient webClient;
    private static final String GEOREF_BASE_URL = "https://apis.datos.gob.ar/georef/api";

    private GeorefService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl(GEOREF_BASE_URL)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Override
    public Mono<String> obtenerProvinciaPorCoordenadas(Double latitud, Double longitud) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/ubicacion")
                        .queryParam("lat", latitud)
                        .queryParam("lon", longitud)
                        .build())
                .retrieve()
                .onStatus(HttpStatusCode::isError, response ->
                        Mono.error(new RuntimeException("Error HTTP: " + response.statusCode()))
                )
                .bodyToMono(ProvinciaInputDTO.class)
                .map(this::extraerNombreProvincia)
                .timeout(Duration.ofSeconds(10))
                .onErrorResume(this::manejarErrorProvincia);
    }

    public String extraerNombreProvincia(ProvinciaInputDTO response) {
        if (response.getUbicacion() != null &&
                response.getUbicacion().getProvincia() != null) {
            return response.getUbicacion().getProvincia().getNombre();
        }
        throw new RuntimeException("No se encontró provincia para las coordenadas");
    }


    public Mono<String> manejarErrorProvincia(Throwable e) {
        System.err.println("Error obteniendo provincia: " + e.getMessage());
        return Mono.just("Desconocido");
    }

    @Override
    public Mono<ProvinciaInputDTO> obtenerUbicacionCompleta(Double latitud, Double longitud) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/ubicacion")
                        .queryParam("lat", latitud)
                        .queryParam("lon", longitud)
                        .build())
                .retrieve()
                .bodyToMono(ProvinciaInputDTO.class);
    }
}
