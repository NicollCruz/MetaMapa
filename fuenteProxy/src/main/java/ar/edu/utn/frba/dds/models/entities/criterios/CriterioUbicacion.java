package ar.edu.utn.frba.dds.models.entities.criterios;

import ar.edu.utn.frba.dds.models.dtos.input.HechoMetaMapaInputDTO;
import lombok.Data;

@Data
public class CriterioUbicacion implements Criterio{

    private Double latitud;
    private Double longitud;


    public CriterioUbicacion(Double latitud, Double longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
    }
    public Boolean aplicarCriterio(HechoMetaMapaInputDTO hecho){
        return (hecho.getLongitud().equals(longitud)
                && hecho.getLatitud().equals(latitud));
    }
}
