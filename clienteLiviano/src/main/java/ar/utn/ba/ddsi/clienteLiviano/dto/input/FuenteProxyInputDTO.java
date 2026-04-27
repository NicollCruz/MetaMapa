package ar.utn.ba.ddsi.clienteLiviano.dto.input;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FuenteProxyInputDTO {
    private Long id;
    private String nombre;
    private String url;
    private String esMetaMapa;
}
