package ar.utn.ba.ddsi.clienteLiviano.dto.input;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResponseInputDTO<T> {
        private int page;
        private int size;
        private long totalElements;
        private long totalPages;
        private List<T> hechos;
}
