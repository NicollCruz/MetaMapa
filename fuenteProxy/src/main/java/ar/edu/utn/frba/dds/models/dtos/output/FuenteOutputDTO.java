package ar.edu.utn.frba.dds.models.dtos.output;

import ar.edu.utn.frba.dds.models.entities.fuentesURL.Fuente;
import lombok.Data;

@Data
public class FuenteOutputDTO {
    private Long id;
    private String nombre;
    private String url;
    private String esMetaMapa;

    public static FuenteOutputDTO from (Fuente fuente) {
        var dto = new FuenteOutputDTO();
        dto.setId(fuente.getId());
        dto.setNombre(fuente.getNombreClave());
        dto.setUrl(fuente.getUrl());
        dto.setEsMetaMapa(fuente.getTipoFuente());
        return dto;
    }
}
