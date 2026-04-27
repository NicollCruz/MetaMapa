package ar.edu.utn.frba.dds.dtos.output.agregador;


import ar.edu.utn.frba.dds.agregador_entities.hechos.Fuente;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ColeccionOutputDTO{
    private String handle;
    private String titulo;
    private String descripcion;
    private Fuente fuenteNueva;
    private String algoritmoDeConsenso;
    private List<HechoOutputDTO> hechosAsociados;
    private List<HechoOutputDTO> hechosConsensuados;
    private List<CriterioOutputDTO> criterios;
    private List<FuenteOutputDTO> fuentes;
    private Long administradorCreador;
    private String nombreCreador;
    private Integer cantidadHechos;

}