package ar.edu.utn.frba.dds.agregador_entities.criterios;

import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "CriterioTitulo")
public class CriterioTitulo extends Criterio {

    @Column(name = "titulo")
    private String titulo;

    @Override public Boolean aplicarCriterio(Hecho hecho){
        return hecho.getTitulo().contains(titulo);
    }
}
