package ar.edu.utn.frba.dds.dtos.output.fuenteProxy;

import lombok.Data;

@Data
public class FuenteOutputDTO {
    private Long id;
    private String nombre;
    private String url;
    private String esMetaMapa;

}
