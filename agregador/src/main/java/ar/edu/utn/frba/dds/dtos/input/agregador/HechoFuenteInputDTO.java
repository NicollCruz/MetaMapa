package ar.edu.utn.frba.dds.dtos.input.agregador;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class HechoFuenteInputDTO { //NOTE: este es el posta posta que recibe agregador
    private Long idOrigen;
    private String titulo;
    private String descripcion;
    private Long categoriaId;
    private String categoria;
    private double latitud;
    private double longitud;
    private Long ciudadId;
    private LocalDate fechaAcontecimiento;
    private LocalDateTime fechaCarga;
    private LocalDate fechaModificacion;
    private String tipoMultimedia;
    private String contenidoMultimediaPath; // A CONTEMPLAR A FUTURO

    private Long propietarioId;
    private String fuente;
    private String tipo;
    private List<ModificacionFuenteInputDTO> modificaciones; //TODO: revisar por hechoModificadoOutput
    private Long administradorAceptorId;
    private Long cantidadModificaciones;

    public HechoFuenteInputDTO(Long idOrigen, String titulo, String descripcion,
                               double latitud, double longitud, Long ciudadId,
                               LocalDateTime fechaCarga, LocalDate fechaModificacion,
                               Long propietarioId, String fuente, String tipo,
                               String contenidoMultimediaPath, String tipoMultimedia,
                               LocalDate fechaAcontecimiento, Long categoriaId, String categoria,
                               Long administradorAceptorId,
                               List<ModificacionFuenteInputDTO> modificaciones) {
        this.idOrigen = idOrigen;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.latitud = latitud;
        this.longitud = longitud;
        this.ciudadId = ciudadId;
        this.fechaCarga = fechaCarga;
        this.fechaModificacion = fechaModificacion;
        this.propietarioId = propietarioId;
        this.fuente = fuente;
        this.tipo = tipo;
        this.contenidoMultimediaPath = contenidoMultimediaPath;
        this.tipoMultimedia = tipoMultimedia;
        this.fechaAcontecimiento = fechaAcontecimiento;
        this.categoriaId = categoriaId;
        this.categoria = categoria;
        this.administradorAceptorId = administradorAceptorId;
        this.modificaciones = modificaciones;
    }

    //    public HechoFuenteInputDTO(Long id, String titulo, String descripcion,
//                               String categoria, double latitud, double longitud,
//                               LocalDateTime fechaCarga, LocalDate fechaAcontecimiento,
//                               LocalDate fechaModificacion, String tipoMultimedia, String contenidoMultimedia,
//                               Long propietarioId, List<ModificacionFuenteInputDTO> modificaciones) {
//
//        this.idOrigen = id;
//        this.titulo = titulo;
//        this.descripcion = descripcion;
//        this.categoria = categoria;
//        this.latitud = latitud;
//        this.longitud = longitud;
//        this.fechaCarga = fechaCarga;
//        this.fechaAcontecimiento = fechaAcontecimiento;
//        this.fechaModificacion = fechaModificacion;
//        this.tipoMultimedia = tipoMultimedia;
//        this.contenidoMultimediaPath = contenidoMultimedia;
//        this.propietarioId = propietarioId;
//        this.modificaciones = modificaciones;
//    }
}

