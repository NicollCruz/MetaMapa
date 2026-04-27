package ar.edu.utn.frba.dds.dtos.input.agregador;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CategoriaInputDTO {
    @NotBlank(message = "El nombre no puede estar vacío.")
    private String nombre;
}
