package ar.edu.utn.frba.dds.models.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FuenteUsadaOutputDTO {
    private String fuenteUsada;
    private String nombreClave;
}
