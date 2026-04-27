package ar.edu.utn.frba.dds.models.entities.criterios;

import ar.edu.utn.frba.dds.models.dtos.input.HechoMetaMapaInputDTO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CriterioTitulo implements Criterio{

    private String titulo;

    public CriterioTitulo(String titulo) {
        this.titulo = titulo;
    }

    @Override public Boolean aplicarCriterio(HechoMetaMapaInputDTO hecho){
        return hecho.getTitulo().equals(titulo);
    }
}
