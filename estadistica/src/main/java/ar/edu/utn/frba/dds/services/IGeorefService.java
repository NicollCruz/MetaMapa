package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.entities.dtos.input.ProvinciaInputDTO;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

public interface IGeorefService {

    Mono<String> obtenerProvinciaPorCoordenadas(Double latitud, Double longitud);

    Mono<ProvinciaInputDTO> obtenerUbicacionCompleta(Double latitud, Double longitud);
}
