package ar.edu.utn.frba.dds.agregador_entities.criterios;

import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "CriterioEliminados")
public class CriterioEliminados extends Criterio {

    @Override
    public Boolean aplicarCriterio(Hecho hecho){
        return !(hecho.getOculto().equals(true));
    }
}
