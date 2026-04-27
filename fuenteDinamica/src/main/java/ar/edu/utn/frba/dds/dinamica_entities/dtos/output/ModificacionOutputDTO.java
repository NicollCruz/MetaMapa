package ar.edu.utn.frba.dds.dinamica_entities.dtos.output;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ModificacionOutputDTO {
    private String usuarioInfo; // usuario que quiere modificar su hecho + titulo + descripcion

    private Long identificador;

    private String nuevoTitulo;

    private String nuevaDescripcion;

    private Long nuevaCategoriaId;

    private String nuevoNombreCategoria;

    private Double nuevaLatitud;

    private Double nuevaLongitud;

    private Long nuevaCiudadId;

    private LocalDate nuevaFechaAcontecimiento;

    private LocalDate nuevaFechaModificacion;

    private String tipoMultimedia;

    private String pathMultimedia;
}
