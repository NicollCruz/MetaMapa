package ar.edu.utn.frba.dds.entities.dtos.output;

import lombok.Data;

import java.time.LocalDate;


//Uso provincia en vez de coordenadas
@Data
public class HechoOutputDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private String provincia;
    private LocalDate fechaAcontecimiento;
    private String contenidoMultimedia; // A CONTEMPLAR A FUTURO

    public HechoOutputDTO(String titulo, String descripcion, String categoria, String provincia, LocalDate fechaAcontecimiento, String contenidoMultimedia) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.provincia = provincia;
        this.fechaAcontecimiento = fechaAcontecimiento;
        this.contenidoMultimedia = contenidoMultimedia;
    }
}
