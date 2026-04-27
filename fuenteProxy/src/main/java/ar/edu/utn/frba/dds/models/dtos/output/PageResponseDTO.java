package ar.edu.utn.frba.dds.models.dtos.output;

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
    private List<HechoFuenteOutputDTO> hechos;
}
