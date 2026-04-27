package ar.edu.utn.frba.dds.dinamica_entities.dtos.output;

import ar.edu.utn.frba.dds.dinamica_entities.dtos.input.HechoFuenteInputDTO;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class PageResponseDTO {
    private int page;
    private int size;
    private long totalElements;
    private long totalPages;
    private List<HechoFuenteInputDTO> hechos;
}
