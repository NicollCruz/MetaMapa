package ar.edu.utn.frba.dds.models.dtos.input;


import ar.edu.utn.frba.dds.models.entities.criterios.Criterio;
import ar.edu.utn.frba.dds.models.entities.hechos.Hecho;

import java.util.List;

public class ColeccionMetaMapaInputDTO {
    private Long identificador;
    private String titulo;
    private String descripcion;
    private List<Hecho> hechosAsociados;
    private List<Criterio> criterios;
    //private List<Fuenteee> fuentesAsociadas;
    private Boolean estaOculto;
    private String handle;  //Entrega 2
}
