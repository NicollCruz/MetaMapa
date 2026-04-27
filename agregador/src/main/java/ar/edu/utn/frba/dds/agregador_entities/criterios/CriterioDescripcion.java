package ar.edu.utn.frba.dds.agregador_entities.criterios;

import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "CriterioDescripcion")
public class CriterioDescripcion extends Criterio {

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Override
    public Boolean aplicarCriterio(Hecho hecho){
        return hecho.getDescripcion().contains(descripcion);
    }
}
