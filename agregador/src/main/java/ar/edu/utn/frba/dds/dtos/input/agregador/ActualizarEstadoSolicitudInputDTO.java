package ar.edu.utn.frba.dds.dtos.input.agregador;

import ar.edu.utn.frba.dds.agregador_entities.solicitudes.Estado;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ActualizarEstadoSolicitudInputDTO {
    @NotNull(message = "Debe incluir un estado de solicitud válido.")
    Estado estado;
    @NotNull(message = "Debe incluir el id del administrador.")
    Long administradorId;
}
