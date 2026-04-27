package ar.edu.utn.frba.dds.services.implementacion;

import ar.edu.utn.frba.dds.ExceptionHandlers.DomainValidationException;
import ar.edu.utn.frba.dds.ExceptionHandlers.ServiceValidationException;
import ar.edu.utn.frba.dds.models.dtos.input.*;
import ar.edu.utn.frba.dds.models.dtos.output.*;
import ar.edu.utn.frba.dds.models.entities.criterios.*;
import ar.edu.utn.frba.dds.models.entities.fuentesURL.Fuente;
import ar.edu.utn.frba.dds.repositories.IFuenteProxyRepository;

import ar.edu.utn.frba.dds.services.IFuenteProxyService;

import org.springframework.stereotype.Service;

import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FuenteProxyService implements IFuenteProxyService {
    private final ClienteProxy clienteProxy;
    private final ClienteMetaMapa clienteMetaMapa;
    private final IFuenteProxyRepository fuenteProxyRepository;
    private String fuenteUsada;
    private String nombreClave;

    public FuenteProxyService(ClienteProxy clienteProxy, ClienteMetaMapa clienteMetaMapa, IFuenteProxyRepository fuenteProxyRepository) {
        this.clienteMetaMapa = clienteMetaMapa;
        this.clienteProxy = clienteProxy;
        this.fuenteProxyRepository = fuenteProxyRepository;
    }

    @Override
    public void configurarFuente(String nombreClave){
        Fuente fuente = fuenteProxyRepository.findByNombreClave(nombreClave)
                .orElseThrow(() -> new DomainValidationException("No se encontró la fuente con nombre clave: " + nombreClave));

        this.nombreClave = fuente.getNombreClave();
        this.fuenteUsada = fuente.getUrl();
    }

    @Override
    public FuenteUsadaOutputDTO obtenerFuenteActual() {
       if(this.fuenteUsada == null) {
           throw new RuntimeException("No se tiene una fuente configurada.");
       }
        return new FuenteUsadaOutputDTO(fuenteUsada, nombreClave);
    }

    @Override
    public List<FuenteOutputDTO> buscarTodasLasFuentes(){
        List<Fuente> fuentes = fuenteProxyRepository.findAll();
        return fuentes.stream().map(FuenteOutputDTO::from).toList();
    }

    @Override
    public Long agregarFuente(FuenteInputDTO fuente) {
        if (fuenteProxyRepository.findByNombreClave(fuente.getNombre()).isPresent()) {
            throw new ServiceValidationException("Ya existe una fuente con el nombre clave: " + fuente.getNombre());
        }

        Fuente nuevafuente = new Fuente();
        nuevafuente.setTipoFuente(fuente.getTipoFuente());
        nuevafuente.setNombreClave(fuente.getNombre());
        nuevafuente.setUrl(fuente.getUrl());
       this.fuenteProxyRepository.save(nuevafuente);
       return nuevafuente.getId();
    }
/*
    public List<HechoFuenteOutputDTO> traerHechos(List<Criterio> criterios) {

        String nombreCategoria = null;
        LocalDate fechaReporteHasta = null;
        LocalDate fechaReporteDesde = null;
        LocalDate fechaAcontecimientoHasta = null;
        LocalDate fechaAcontecimientoDesde = null;
        String ubicacion = null;

        if (criterios.stream().anyMatch(criterio -> criterio instanceof CriterioCategoria)) {
            CriterioCategoria criterioCategoria = (CriterioCategoria) criterios.stream()
                    .filter(criterio -> criterio instanceof CriterioCategoria)
                    .findFirst()
                    .orElse(null);

            nombreCategoria = criterioCategoria.getCategoria().getNombre();
        }

        if (criterios.stream().anyMatch(criterio -> criterio instanceof CriterioFechaCarga)) {
            CriterioFechaCarga criterioFechaCarga = (CriterioFechaCarga) criterios.stream()
                    .filter(criterio -> criterio instanceof CriterioFechaCarga)
                    .findFirst()
                    .orElse(null);

            fechaReporteHasta = criterioFechaCarga.getFechaHasta();
            fechaReporteDesde = criterioFechaCarga.getFechaDesde();
        }

        if (criterios.stream().anyMatch(criterio -> criterio instanceof CriterioFecha)) {
            CriterioFecha criterioFecha = (CriterioFecha) criterios.stream()
                    .filter(criterio -> criterio instanceof CriterioFecha)
                    .findFirst()
                    .orElse(null);

            fechaAcontecimientoHasta = criterioFecha.getFechaHasta();
            fechaAcontecimientoDesde = criterioFecha.getFechaDesde();
        }

        if (criterios.stream().anyMatch(criterio -> criterio instanceof CriterioUbicacion)) {
            CriterioUbicacion criterioUbicacion = (CriterioUbicacion) criterios.stream()
                    .filter(criterio -> criterio instanceof CriterioUbicacion)
                    .findFirst()
                    .orElse(null);

            ubicacion = criterioUbicacion.getLatitud() + "," + criterioUbicacion.getLongitud();
        }

        return obtenerTodosLosHechos(1,10, nombreCategoria, fechaReporteDesde, fechaReporteHasta, fechaAcontecimientoDesde, fechaAcontecimientoHasta, ubicacion).block();
    }
*/
    public Mono<PageResponseDTO> obtenerTodosLosHechos(int page, int size, String categoria,
                                                        LocalDate fechaReporteDesde, LocalDate fechaReporteHasta,
                                                        LocalDate fechaAcontecimientoDesde, LocalDate fechaAcontecimientoHasta, String ubicacion) {

        validarFuenteConfigurada();
        if (fechaReporteDesde != null && fechaReporteHasta != null && fechaReporteDesde.isAfter(fechaReporteHasta)) {
            throw new ServiceValidationException("La fecha de reporte desde no puede ser posterior a la fecha hasta.");
        }
        if (fechaAcontecimientoDesde != null && fechaAcontecimientoHasta != null && fechaAcontecimientoDesde.isAfter(fechaAcontecimientoHasta)) {
            throw new ServiceValidationException("La fecha de acontecimiento desde no puede ser posterior a la fecha hasta.");
        }

        if (esFuenteMetaMapa(this.fuenteUsada)) {
            return clienteMetaMapa.obtenerHechos(this.fuenteUsada, categoria, fechaReporteDesde, fechaReporteHasta, fechaAcontecimientoDesde, fechaAcontecimientoHasta, ubicacion)
                    .map(hechos -> hechos.stream().map(this::convertirMetaAHecho).toList())
                    .map(convertidos -> {
                        int total = convertidos.size();
                        int start = page * size;
                        int end = Math.min(start + size, total);
                        List<HechoFuenteOutputDTO> sublist = start >= total ? List.of() : convertidos.subList(start, end);

                        return new PageResponseDTO(
                                page,
                                size,
                                total,
                                (long) Math.ceil((double) total / size),
                                sublist
                        );
                    });

        } else {
            return clienteProxy.obtenerHechos(this.fuenteUsada, page, size)
                    .map(response -> {
                        List<HechoFuenteOutputDTO> hechos = response.getData().stream()
                                .map(this::convertirAHecho)
                                .toList();

                        return new PageResponseDTO(
                                response.getCurrent_page(),
                                size,
                                response.getTotal(),
                                response.getLast_page(),
                                hechos
                        );
                    });
        }
    }

    public Mono<HechoFuenteOutputDTO> obtenerHechoPorId(Long id) {
        validarFuenteConfigurada();
        return clienteProxy.obtenerHechoPorId(this.fuenteUsada, id)
                .map(this::convertirAHecho)
                .switchIfEmpty(Mono.error(new DomainValidationException("No se encontró el hecho con ID: " + id)));
    }

    public Mono<List<ColeccionOutputDTO>> obtenerColecciones() {
        validarFuenteConfigurada();
        return clienteMetaMapa.obtenerColecciones(this.fuenteUsada)
                        .map(listaDto ->listaDto.stream()
                        .map(this::convertirAColeccion)
                        .toList()
        );

    }

    public Mono<List<HechoFuenteOutputDTO>> obtenerHechosPorColeccion(String identificador, String categoria, LocalDate fechaReporteDesde,
                                                                      LocalDate fechaReporteHasta, LocalDate fechaAcontecimientoDesde,
                                                                      LocalDate fechaAcontecimientoHasta, String ubicacion) {
        validarFuenteConfigurada();
        return clienteMetaMapa.obtenerHechosPorColeccionMETA(this.fuenteUsada, identificador, categoria, fechaReporteDesde, fechaReporteHasta, fechaAcontecimientoDesde, fechaAcontecimientoHasta, ubicacion)
                .map(hechos -> hechos.stream().map(this::convertirMetaAHecho).toList());
    }

    //devuelve el codigo de estado
    public Mono<Integer> crearSolicitudEliminacion(SolicitudInputDTO solicitud) {
        validarFuenteConfigurada();
        SolicitudMetaMapaInputDTO newSolicitud = convertirASolicitudMetaMapaDTO(solicitud);
        if (newSolicitud == null) {
            throw new ServiceValidationException("La solicitud está mal formada o incompleta.");
        }
        return clienteMetaMapa.crearSolicitudEliminacion(this.fuenteUsada, newSolicitud);
    }

    private boolean esFuenteMetaMapa(String fuente) {
        return fuenteProxyRepository
                .findByNombreClaveAndTipoFuente(fuente, "MetaMapa")
                .isPresent();
    }
    private void validarFuenteConfigurada() {
        if (this.fuenteUsada == null || this.fuenteUsada.isBlank()) {
            throw new ServiceValidationException("No se ha configurado ninguna fuente activa.");
        }
    }
    private SolicitudMetaMapaInputDTO convertirASolicitudMetaMapaDTO(SolicitudInputDTO solicitud) {
        return null;
    }

    private HechoFuenteOutputDTO convertirAHecho(HechoProxyInputDTO hecho) {
        return new HechoFuenteOutputDTO(
                hecho.getId(),
                hecho.getTitulo(),
                hecho.getDescripcion(),
                hecho.getCategoria(),
                hecho.getLatitud(),
                hecho.getLongitud(),
                hecho.getFecha_hecho().toLocalDate(),
                hecho.getCreated_at(),
                hecho.getUpdated_at().toLocalDate(),
                null,
                null,
                "PROXY",
                this.nombreClave
        );

    }

    private HechoFuenteOutputDTO convertirMetaAHecho(HechoMetaMapaInputDTO hecho) {
        return new HechoFuenteOutputDTO(
                hecho.getId(),
                hecho.getTitulo(),
                hecho.getDescripcion(),
                hecho.getCategoria(),
                hecho.getLatitud(),
                hecho.getLongitud(),
                hecho.getFechaAcontecimiento(),
                hecho.getFechaReporte(),
                hecho.getFechaModificacion(),
                hecho.getContenidoMultimedia().getTipo(),
                hecho.getContenidoMultimedia().getContenido(),
                "PROXY",
                this.nombreClave
        );
    }

    private ColeccionOutputDTO convertirAColeccion(ColeccionMetaMapaInputDTO coleccion) {
        //TODO: CONVERTIR COLECCIONMETAMAPADTO A COLECCION
        return new ColeccionOutputDTO(
                null,null,null, null,null,null
        );
    }
}
