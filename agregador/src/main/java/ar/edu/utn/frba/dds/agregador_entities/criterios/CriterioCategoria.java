package ar.edu.utn.frba.dds.agregador_entities.criterios;

import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import ar.edu.utn.frba.dds.dtos.input.agregador.CriterioInputDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "CriterioCategoria")
public class CriterioCategoria extends Criterio {

    @Column(name = "categoriaId", nullable = false)
    private Long categoriaId;

    @Override
    public Boolean aplicarCriterio(Hecho hecho){
        return hecho.getCategoriaId().equals(categoriaId);
    }
}
