package ar.edu.utn.frba.dds.models.entities.hechos;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class Hecho
{
    // Datos inherentes del hecho
    private Long identificador;
    private String titulo;
    private String descripcion;
    private Categoria categoria;
    private Double latitud;
    private Double longitud;
    private LocalDate fechaAcontecimiento;
    private LocalDateTime fechaCarga;
    private LocalDate fechaDeModificacion;
    private ContenidoMultimedia contenidoMultimedia; // A CONTEMPLAR A FUTURO
    private Boolean oculto;
    private String nombre; //NOTE: NOMBRE DEL CSV -OJO-

    public Hecho(String titulo, String descripcion, String nombre, Categoria categoria, Double latitud, Double longitud, LocalDate fechaAcontecimiento) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.nombre = nombre;
        this.categoria = categoria;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fechaAcontecimiento = fechaAcontecimiento;
    }
}
