package ar.edu.utn.frba.dds.dtos.input.fuenteEstatica;

import ar.edu.utn.frba.dds.dtos.input.agregador.HechoFuenteInputDTO;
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
