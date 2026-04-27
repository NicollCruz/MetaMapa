package ar.edu.utn.frba.dds.dtos.input.agregador;

import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class CrearSolicitudInputDTO {
    @NotNull(message = "¡Debe incluir datos de la solicitud!")
    private SolicitudInputDTO solicitud;
    private Long idUsuario;
}
