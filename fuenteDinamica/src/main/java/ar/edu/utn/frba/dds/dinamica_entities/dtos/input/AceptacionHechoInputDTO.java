package ar.edu.utn.frba.dds.dinamica_entities.dtos.input;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class AceptacionHechoInputDTO {
    @NotNull(message = "Debe introducir un identificador de usuario.")
    @Positive(message = "El identificador no puede ser negativo.")
    private Long administradorId;

    @NotNull(message = "El nuevo estado no puede ser aceptado")
    private Boolean aceptado;
}
