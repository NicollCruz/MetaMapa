package ar.edu.utn.frba.dds.models.dtos.input;

import lombok.Data;

@Data
public class FuenteInputDTO {
    private String nombre;
    private String url;
    private String tipoFuente;
}
