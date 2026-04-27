package ar.utn.ba.ddsi.clienteLiviano.dto.output;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class DevolucionModificacionInputDTO {
    @NotNull(message = "Debe introducir el identificador de un usuario")
    @Positive(message = "Debe introducir un identificador positivo")
    private Long administradorId;

    @NotNull(message = "Debe introducir un id de modificacion")
    private Long modificacionId;

    @NotBlank(message = "Debe introducir una acción")
    private String tipo; // APROBADO, RECHAZADO, PENDIENTE, SUGERENCIA

    private String sugerencia;
}
