package ar.edu.utn.frba.dds.dinamica_entities.dtos.output;


import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@AllArgsConstructor
@Data
public class HechoOutputDTO {
    private String idHecho;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private LocalDate fechaAcontecimiento;
    private LocalDate fechaModificacion;
    private String tipoMultimedia;
    private String contenidoMultimedia;
    private Long idUsuario;
    private String nombreUsuario;
    private String nombreFuente;
    private String nombreCiudad;
    private String nombreProvincia;
    //private String ciudad;
    //private String provincia;
}