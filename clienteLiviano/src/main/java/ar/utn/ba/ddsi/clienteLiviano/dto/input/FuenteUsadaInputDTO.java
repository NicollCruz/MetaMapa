package ar.utn.ba.ddsi.clienteLiviano.dto.input;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FuenteUsadaInputDTO {
    private String fuenteUsada;
    private String nombreClave;
}
