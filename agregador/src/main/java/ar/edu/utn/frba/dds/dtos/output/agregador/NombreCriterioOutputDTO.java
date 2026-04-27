package ar.edu.utn.frba.dds.dtos.output.agregador;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class NombreCriterioOutputDTO {
    String nombreCriterio;
    Integer cantidadParametros;
}
