package ar.edu.utn.frba.dds.agregador_entities.criterios;

import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS) // cada subclase tendrá su tabla
public abstract class Criterio {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO) // funciona con TABLE_PER_CLASS
    private Long id;

    public abstract Boolean aplicarCriterio(Hecho hecho);
}
