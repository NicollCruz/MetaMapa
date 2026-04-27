package ar.edu.utn.frba.dds.dtos.input.agregador;

import ar.edu.utn.frba.dds.agregador_entities.hechos.ContenidoMultimedia;
import lombok.Data;

import java.time.LocalDate;

@Data
public class HechoInputDTO {
    private Long identificador; // necesario agregarlo
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private LocalDate fechaAcontecimiento;
    private ContenidoMultimedia contenidoMultimedia; // A CONTEMPLAR A FUTURO
}