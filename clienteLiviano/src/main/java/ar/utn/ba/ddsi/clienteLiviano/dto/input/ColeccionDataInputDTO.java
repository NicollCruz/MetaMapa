package ar.utn.ba.ddsi.clienteLiviano.dto.input;

import ar.utn.ba.ddsi.clienteLiviano.dto.output.CriterioOutputDTO;
import lombok.Data;

import java.util.List;

@Data
public class ColeccionDataInputDTO {
    private String handle;
    private String titulo;
    private String descripcion;
    private String nombreCreador;
    private Integer cantidadHechos;
    private String fuenteNueva;
    //private List<CriterioOutputDTO> criterios;
}
