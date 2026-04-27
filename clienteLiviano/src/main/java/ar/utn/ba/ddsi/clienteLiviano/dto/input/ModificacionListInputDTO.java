package ar.utn.ba.ddsi.clienteLiviano.dto.input;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ModificacionListInputDTO {
    private Long identificador;
    private String tituloOrigen;
    private String usuarioInfo;

}
