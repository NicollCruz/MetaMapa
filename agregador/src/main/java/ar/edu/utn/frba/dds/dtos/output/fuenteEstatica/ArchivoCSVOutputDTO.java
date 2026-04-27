package ar.edu.utn.frba.dds.dtos.output.fuenteEstatica;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ArchivoCSVOutputDTO {
    private Long identificador;
    private String nombre;
}
