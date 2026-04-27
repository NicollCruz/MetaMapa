package ar.edu.utn.frba.dds.models.dtos.output;

import lombok.Data;

import java.util.List;

@Data
public class ColeccionOutputDTO {
    private String titulo;
    private String descripcion;
    private List<CriterioOutputDTO> criterios;
    private List<String> fuentesAsociadas; //Entrega 2
    private Boolean estaOculto;
    private String handle;  //Entrega 2


    public ColeccionOutputDTO(String titulo, String descripcion, List<CriterioOutputDTO> criterios,
                              List<String> fuentesAsociadas,
                              Boolean estaOculto, String handle) {}
}
