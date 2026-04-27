package ar.edu.utn.frba.dds.models.dtos.input;


import ar.edu.utn.frba.dds.models.entities.hechos.ContenidoMultimedia;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class HechoMetaMapaInputDTO {
    private long id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private LocalDate fechaAcontecimiento;
    private LocalDateTime fechaReporte; //para los queryparams.
    private LocalDate fechaModificacion;
    private ContenidoMultimedia contenidoMultimedia;

}