package ar.utn.ba.ddsi.clienteLiviano.dto.input;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ModificacionDetalleInputDTO {



    private Long hechoId;//id origen
    private String propuestaPorUsuario; // Nombre del usuario

    private ModificacionDetalleCompInputDTO titulo;
    private ModificacionDetalleCompInputDTO descripcion;
    private ModificacionDetalleCompInputDTO nombreCategoria;
    private ModificacionDetalleCompInputDTO fechaAcontecimiento;
    private ModificacionDetalleCompInputDTO nombreCiudad;
    private ModificacionDetalleCompInputDTO latitud;
    private ModificacionDetalleCompInputDTO longitud;
    private ModificacionDetalleCompInputDTO pathMultimedia;
    private ModificacionDetalleCompInputDTO tipoMultimedia;

}