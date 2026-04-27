package ar.utn.ba.ddsi.clienteLiviano.dto.input;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class AceptacionHechoInputDTO {
    @NotNull(message = "Debe introducir un identificador de usuario.")
    //@Positive(message = "El identificador no puede ser negativo.")
    private Long administradorId;

    @NotNull(message = "La aceptación no puede ser nula")
    private Boolean aceptado;
}
