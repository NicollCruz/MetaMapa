package ar.edu.utn.frba.dds.dtos.input.agregador;

import ar.edu.utn.frba.dds.dtos.output.agregador.HechoOutputDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResponseHechoDTO {
    private int page;
    private int size;
    private Long totalElementos;
    private int totalPaginas;
    private List<HechoOutputDTO> hechos;
}
