package ar.edu.utn.frba.dds.models.entities.criterios;

import ar.edu.utn.frba.dds.models.dtos.input.HechoMetaMapaInputDTO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CriterioFecha implements Criterio{

    private LocalDate fechaDesde;
    private LocalDate fechaHasta;

    public CriterioFecha(LocalDate fechaDesde, LocalDate fechaHasta) {
        this.fechaDesde = fechaDesde;
        this.fechaHasta = fechaHasta;
    }

    @Override public Boolean aplicarCriterio(HechoMetaMapaInputDTO hecho){
        LocalDate fecha = hecho.getFechaAcontecimiento();
        return  ( fecha.equals(fechaDesde) || fecha.isBefore(fechaHasta) ) &&
        (fecha.equals(fechaHasta) || fecha.isAfter(fechaDesde));
    }
}
