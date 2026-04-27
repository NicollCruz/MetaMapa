package ar.edu.utn.frba.dds.models.dtos.output;

import ar.edu.utn.frba.dds.models.entities.hechos.ContenidoMultimedia;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data

public class HechoFuenteOutputDTO {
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
    private String contenidoMultimediaPath;

    private Long propietarioId;
    private String fuente;
    private String tipo;
    private List<HechoModificadoOutputDTO> modificaciones; //TODO: revisar por hechoModificadoOutput
    private Long administradorAceptorId;

    public HechoFuenteOutputDTO(Long idOrigen, String titulo, String descripcion,
                                String categoria, double latitud, double longitud,
                                LocalDate fechaAcontecimiento, LocalDateTime fechaCarga,
                                LocalDate fechaModificacion, String tipoMultimedia,
                                String contenidoMultimediaPath, String fuente, String tipo) {
        this.idOrigen = idOrigen;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fechaAcontecimiento = fechaAcontecimiento;
        this.fechaCarga = fechaCarga;
        this.fechaModificacion = fechaModificacion;
        this.tipoMultimedia = tipoMultimedia;
        this.contenidoMultimediaPath = contenidoMultimediaPath;
        this.fuente = fuente;
        this.tipo = tipo;
    }
}

