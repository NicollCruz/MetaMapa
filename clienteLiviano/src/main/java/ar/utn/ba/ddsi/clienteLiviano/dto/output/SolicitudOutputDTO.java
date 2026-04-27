package ar.utn.ba.ddsi.clienteLiviano.dto.output;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SolicitudOutputDTO {
    @NotBlank(message = "¡Debe incluir una descripción!")
    private String descripcion;
    @NotNull(message = "¡Debe incluir el identificador del hecho!")
    private Long identificadorHecho;
}
