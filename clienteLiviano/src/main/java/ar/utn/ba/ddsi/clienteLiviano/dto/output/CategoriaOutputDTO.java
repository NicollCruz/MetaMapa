package ar.utn.ba.ddsi.clienteLiviano.dto.output;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CategoriaOutputDTO {
    @NotBlank(message = "El nombre no puede estar vacío.")
    private String nombre;
}
