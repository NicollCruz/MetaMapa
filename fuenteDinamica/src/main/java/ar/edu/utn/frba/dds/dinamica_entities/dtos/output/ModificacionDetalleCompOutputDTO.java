package ar.edu.utn.frba.dds.dinamica_entities.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ModificacionDetalleCompOutputDTO {

    private Object valorActual;   // Valor del Hecho Original
    private Object valorPropuesto; // Valor del Hecho Propuesto
}
