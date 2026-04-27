package ar.edu.utn.frba.dds.models.entities.criterios;

import ar.edu.utn.frba.dds.models.dtos.input.HechoMetaMapaInputDTO;
import ar.edu.utn.frba.dds.models.entities.hechos.Categoria;
import lombok.Data;

@Data
public class CriterioCategoria implements Criterio{

    private Categoria categoria;

    public CriterioCategoria(Categoria categoria){
        this.categoria = categoria;
    }

    @Override
    public Boolean aplicarCriterio(HechoMetaMapaInputDTO hecho){
        return hecho.getCategoria().equals(categoria.getNombre());
    }
}
