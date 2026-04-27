package ar.edu.utn.frba.dds.dtos.input.agregador;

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
