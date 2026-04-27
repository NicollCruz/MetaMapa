package ar.utn.ba.ddsi.clienteLiviano.dto.input;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FuenteInputDTO {
    private Long id;
    private String fuenteOrigen;
    private String nombreFuente;
}
