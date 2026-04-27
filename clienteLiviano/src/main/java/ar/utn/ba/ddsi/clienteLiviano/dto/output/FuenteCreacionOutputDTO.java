package ar.utn.ba.ddsi.clienteLiviano.dto.output;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FuenteCreacionOutputDTO {
    private String nombre;
    private String url;
    private String tipoFuente;
}
