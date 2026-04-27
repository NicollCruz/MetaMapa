package ar.edu.utn.frba.dds.services.implementacion.clientes;

import ar.edu.utn.frba.dds.dtos.input.georef.GeorefResponseInputDTO;
import ar.edu.utn.frba.dds.dtos.input.georef.MunicipioResponseInputDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class GeorefClient {
    private final WebClient webClient;

    public GeorefClient(WebClient.Builder builder) {
        this.webClient = builder.baseUrl("https://apis.datos.gob.ar/georef/api").build();
    }

    public Mono<GeorefResponseInputDTO> getUbicacion(Double lat, Double lon) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/ubicacion")
                        .queryParam("lat", lat)
                        .queryParam("lon", lon)
                        .build())
                .retrieve()
                .bodyToMono(GeorefResponseInputDTO.class);
    }
    //TODO nicoll: para llenar la bd con todos los municipios consumir
    // https://apis.datos.gob.ar/georef/api/municipios
    public Mono<MunicipioResponseInputDTO> getMunicipios(int inicio, int max) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/municipios")
                        .queryParam("campos", "centroide,id,nombre,provincia")
                        .queryParam("inicio", inicio)
                        .queryParam("max", max)
                        .build())
                .retrieve()
                .bodyToMono(MunicipioResponseInputDTO.class);
    }
}