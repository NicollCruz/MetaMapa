package ar.utn.ba.ddsi.clienteLiviano.dto.output;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class NombreCriterioDTO {
    String nombreCriterio;
    Integer cantidadParametros;
}

