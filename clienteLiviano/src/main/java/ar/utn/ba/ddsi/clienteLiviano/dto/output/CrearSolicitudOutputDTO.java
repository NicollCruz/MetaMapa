package ar.utn.ba.ddsi.clienteLiviano.dto.output;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CrearSolicitudOutputDTO {
    @NotNull(message = "¡Debe incluir datos de la solicitud!")
    private SolicitudOutputDTO solicitud;
    private Long idUsuario;
}
