package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.models.dtos.input.FuenteInputDTO;
import ar.edu.utn.frba.dds.models.dtos.output.*;
import ar.edu.utn.frba.dds.models.dtos.input.SolicitudInputDTO;
import ar.edu.utn.frba.dds.models.entities.criterios.Criterio;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;

public interface IFuenteProxyService {

    void configurarFuente(String nombreClave);

    List<FuenteOutputDTO> buscarTodasLasFuentes();

    Long agregarFuente(FuenteInputDTO fuente);

    Mono<PageResponseDTO> obtenerTodosLosHechos(int page, int size, String categoria, LocalDate fechaReporteDesde, LocalDate fechaReporteHasta, LocalDate fechaAcontecimientoDesde, LocalDate fechaAcontecimientoHasta, String ubicacion);

    Mono<HechoFuenteOutputDTO> obtenerHechoPorId(Long id);

    Mono<List<ColeccionOutputDTO>> obtenerColecciones();

    Mono<List<HechoFuenteOutputDTO>> obtenerHechosPorColeccion(String identificador, String categoria,
                                                               LocalDate fechaReporteDesde, LocalDate fechaReporteHasta,
                                                               LocalDate fechaAcontecimientoDesde, LocalDate fechaAcontecimientoHasta, String ubicacion);

    Mono<Integer> crearSolicitudEliminacion(SolicitudInputDTO solicitud);

    FuenteUsadaOutputDTO obtenerFuenteActual();
}