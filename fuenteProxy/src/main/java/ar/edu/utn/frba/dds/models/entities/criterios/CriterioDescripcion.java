package ar.edu.utn.frba.dds.models.entities.criterios;

import ar.edu.utn.frba.dds.models.dtos.input.HechoMetaMapaInputDTO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CriterioDescripcion implements Criterio{

    private String descripcion;

    public CriterioDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public Boolean aplicarCriterio(HechoMetaMapaInputDTO hecho){
        return hecho.getDescripcion().equals(descripcion);
    }
}
