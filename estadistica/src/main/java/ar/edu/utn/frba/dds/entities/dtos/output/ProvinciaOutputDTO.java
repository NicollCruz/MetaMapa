package ar.edu.utn.frba.dds.entities.dtos.output;

import lombok.Data;

@Data
public class ProvinciaOutputDTO {
    String nombreProvincia;
    Integer cantidadDeHechos;

    public ProvinciaOutputDTO(String nombreProvincia, Integer cantidadDeHechos) {
        this.nombreProvincia = nombreProvincia;
        this.cantidadDeHechos = cantidadDeHechos;
    }
}
