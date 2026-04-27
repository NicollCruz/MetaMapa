package ar.edu.utn.frba.dds.dtos.output.agregador;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class PageResponseAgregadorDTO<T> {
    private int page;
    private int size;
    private long totalElements;
    private long totalPages;
    private List<T> hechos;
}
