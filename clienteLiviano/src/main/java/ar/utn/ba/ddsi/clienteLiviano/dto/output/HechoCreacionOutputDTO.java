package ar.utn.ba.ddsi.clienteLiviano.dto.output;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class HechoCreacionOutputDTO {
    private String titulo;
    private String descripcion;
    private Long categoriaId;
    private Double latitud;
    private Double longitud;
    private Long ciudadId;
    private LocalDate fechaAcontecimiento;
    private String tipoMultimedia;
    private String pathMultimedia;
    private Long usuarioId;
}
