package ar.edu.utn.frba.dds.dtos.output.agregador;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class HechoOutputDTO {
    private Long idHecho;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private LocalDate fechaAcontecimiento;
    private LocalDate fechaModificacion;
    private String tipoMultimedia;
    private String contenidoMultimedia; // A CONTEMPLAR A FUTURO en el filesystem
    private Long idUsuario;
    private String nombreUsuario;
    private String nombreFuente;
    private String idOrigen;
    private String nombreCiudad;
    private String nombreProvincia;
}