package ar.edu.utn.frba.dds.entities.dtos.input;

import lombok.Data;

import java.util.List;

@Data
public class ColeccionInputDTO {
    private String handle;
    private String titulo;
    private String descripcion;
    private List<HechoInputDTO> hechosAsociados;
    private List<HechoInputDTO> hechosConsensuados;
    // private List<CriterioOutputDTO> criterios; // Pienso que no es necesario
    // private List<Fuente> fuentesAsociadas; // Pienso que no es necesario
    private Long administradorCreador;
    // private AlgoritmoDeConsenso algoritmoDeConsenso; //TODO: Deberia pasar string, pero es necesario que el front lo sepa?
    private Boolean estaOculto;

}
