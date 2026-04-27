package ar.edu.utn.frba.dds.dinamica_entities.dtos.output;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ModificacionDetalleOutputDTO {


    // Datos de la solicitud
    private Long hechoId;
    private String propuestaPorUsuario; // Nombre del usuario

    // Contenedores de Comparación (Necesitas una clase interna o un DTO para envolver los valores)
    private ModificacionDetalleCompOutputDTO titulo;
    private ModificacionDetalleCompOutputDTO descripcion;
    private ModificacionDetalleCompOutputDTO nombreCategoria;
    private ModificacionDetalleCompOutputDTO fechaAcontecimiento;
    private ModificacionDetalleCompOutputDTO nombreCiudad;
    private ModificacionDetalleCompOutputDTO latitud;
    private ModificacionDetalleCompOutputDTO longitud;
    private ModificacionDetalleCompOutputDTO pathMultimedia;
    private ModificacionDetalleCompOutputDTO tipoMultimedia;

}