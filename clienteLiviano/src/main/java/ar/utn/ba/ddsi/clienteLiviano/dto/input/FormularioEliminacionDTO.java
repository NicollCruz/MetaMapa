package ar.utn.ba.ddsi.clienteLiviano.dto.input;

import lombok.Data;

@Data
public class FormularioEliminacionDTO {
    private Long id;
    private String coleccion_handle;
    private Long id_hecho;
    private String descripcion;
}
