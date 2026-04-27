package ar.utn.ba.ddsi.clienteLiviano.dto.output;


import ar.utn.ba.ddsi.clienteLiviano.dto.input.FuenteInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.HechoInputDTO;
import lombok.Data;

import java.util.List;

@Data
public class ColeccionDTO {
    private String handle;
    private String titulo;
    private String descripcion;
    //La agrego por el form de html para mandar fuente de coleccion
    //private String fuenteNueva;
    private String algoritmoDeConsenso;
    private List<HechoInputDTO> hechosAsociados;
    private List<HechoInputDTO> hechosConsensuados;
    private List<CriterioOutputDTO> criterios;
    private List<FuenteInputDTO> fuentes;
    private Long administradorCreador;
    private String nombreCreador;
    private Integer cantidadHechos;

    public boolean tieneFuente(Long idFuente) {
        if (this.fuentes == null || idFuente == null) return false;
        return this.fuentes.stream()
                .anyMatch(f -> f.getId().equals(idFuente));
    }
}
