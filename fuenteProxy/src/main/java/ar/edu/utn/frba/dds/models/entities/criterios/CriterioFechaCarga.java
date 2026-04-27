package ar.edu.utn.frba.dds.models.entities.criterios;

import ar.edu.utn.frba.dds.models.dtos.input.HechoMetaMapaInputDTO;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CriterioFechaCarga implements Criterio {

    private LocalDate fechaDesde;
    private LocalDate fechaHasta;

    public CriterioFechaCarga(LocalDate fechaDesde, LocalDate fechaHasta) {
        this.fechaDesde = fechaDesde;
        this.fechaHasta = fechaHasta;
    }

    @Override public Boolean aplicarCriterio(HechoMetaMapaInputDTO hecho){
        LocalDate fecha = hecho.getFechaAcontecimiento();
        return  ( fecha.equals(fechaDesde) || fecha.isBefore(fechaHasta) ) && (fecha.equals(fechaHasta) || fecha.isAfter(fechaDesde));
    }

}
