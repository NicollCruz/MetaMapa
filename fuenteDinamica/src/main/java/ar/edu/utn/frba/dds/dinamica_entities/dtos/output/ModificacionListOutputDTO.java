package ar.edu.utn.frba.dds.dinamica_entities.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ModificacionListOutputDTO {
    private Long identificador;
    private String tituloOrigen;
    private String usuarioInfo;

}
