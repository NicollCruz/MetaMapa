package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.entities.dtos.input.CategoriaInputDTO;
import ar.edu.utn.frba.dds.entities.dtos.input.ColeccionInputDTO;
import ar.edu.utn.frba.dds.entities.dtos.input.HechoInputDTO;
import ar.edu.utn.frba.dds.entities.dtos.input.SolicitudInputDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IWebClientService {
    Mono<List<HechoInputDTO>> obtenerHechos(String coleccionHandle);
    Mono<List<ColeccionInputDTO>> obtenerColecciones();
    Mono<List<CategoriaInputDTO>> obtenerCategorias();

    Mono<List<SolicitudInputDTO>> obtenerSolicitudes();
}
