package ar.edu.utn.frba.dds.dtos.input.agregador;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SolicitudInputDTO {
    @NotBlank(message = "¡Debe incluir una descripción!")
    private String descripcion;
    @NotBlank(message = "¡Debe incluir el identificador del hecho!")
    private Long identificadorHecho;
}