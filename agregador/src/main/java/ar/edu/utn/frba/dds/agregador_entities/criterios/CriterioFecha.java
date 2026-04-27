package ar.edu.utn.frba.dds.agregador_entities.criterios;

import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "CriterioFecha")
public class CriterioFecha extends Criterio {

    @Column(name = "fechaDesde")
    private LocalDate fechaDesde;
    @Column(name = "fechaHasta")
    private LocalDate fechaHasta;


    @Override public Boolean aplicarCriterio(Hecho hecho){
        LocalDate fecha = hecho.getFechaAcontecimiento();
        return  ( fecha.equals(fechaDesde) || fecha.isBefore(fechaHasta) ) &&
        (fecha.equals(fechaHasta) || fecha.isAfter(fechaDesde));
    }
}
