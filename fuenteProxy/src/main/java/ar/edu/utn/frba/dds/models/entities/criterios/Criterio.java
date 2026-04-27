package ar.edu.utn.frba.dds.models.entities.criterios;

import ar.edu.utn.frba.dds.models.dtos.input.HechoMetaMapaInputDTO;

public interface Criterio
{
    Boolean aplicarCriterio(HechoMetaMapaInputDTO hecho);
}
