package ar.edu.utn.frba.dds.entities.dtos.output;

import lombok.Data;

@Data
public class CategoriaOutputDTO {
    String nombreCategoria;
    Integer cantidadDeHechos;
    String horarioConMasHechos;

    public CategoriaOutputDTO(String nombreCategoria, Integer cantidadDeHechos, String horarioConMasHechos) {
        this.nombreCategoria = nombreCategoria;
        this.cantidadDeHechos = cantidadDeHechos;
        this.horarioConMasHechos = horarioConMasHechos;
    }
}
