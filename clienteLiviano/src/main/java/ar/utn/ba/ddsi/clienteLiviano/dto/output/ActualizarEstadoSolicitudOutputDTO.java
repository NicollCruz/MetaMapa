package ar.utn.ba.ddsi.clienteLiviano.dto.output;


import ar.utn.ba.ddsi.clienteLiviano.dto.input.Estado;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ActualizarEstadoSolicitudOutputDTO {
    @NotNull(message = "Debe incluir un estado de solicitud válido.")
    Estado estado;
    @NotNull(message = "Debe incluir el id del administrador.")
    Long administradorId;
}
