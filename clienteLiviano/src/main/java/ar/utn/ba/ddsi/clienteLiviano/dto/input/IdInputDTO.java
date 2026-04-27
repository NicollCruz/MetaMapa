package ar.utn.ba.ddsi.clienteLiviano.dto.input;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class IdInputDTO {
    @NotNull(message = "Debe introducirse una id.")
    @Positive(message = "Debe introducir ids positivas.")
    private Long usuarioId;
}
