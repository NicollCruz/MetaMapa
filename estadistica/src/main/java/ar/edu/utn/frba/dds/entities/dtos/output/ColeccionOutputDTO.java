package ar.edu.utn.frba.dds.entities.dtos.output;

import lombok.Data;

@Data
public class ColeccionOutputDTO {
    String nombre;
    String provinciaConMasHechos;
    String horarioConMasHechos;

    public ColeccionOutputDTO(String nombre, String provinciaConMasHechos, String horarioConMasHechos) {
        this.nombre = nombre;
        this.provinciaConMasHechos = provinciaConMasHechos;
        this.horarioConMasHechos = horarioConMasHechos;
    }
}
