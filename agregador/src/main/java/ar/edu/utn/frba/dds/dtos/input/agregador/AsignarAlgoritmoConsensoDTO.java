package ar.edu.utn.frba.dds.dtos.input.agregador;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AsignarAlgoritmoConsensoDTO {
    @NotNull(message = "El id del usuario es requerido.")
    private Long idUsuario;
    @NotBlank(message = "El tipo de consenso es requerido.")
    private String tipo;
}