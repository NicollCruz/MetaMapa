package ar.utn.ba.ddsi.clienteLiviano.dto.input;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ModificacionDetalleCompInputDTO{

    private Object valorActual;   // Valor del Hecho Original
    private Object valorPropuesto; // Valor del Hecho Propuesto
}
