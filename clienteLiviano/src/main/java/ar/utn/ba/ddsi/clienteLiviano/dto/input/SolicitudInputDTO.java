package ar.utn.ba.ddsi.clienteLiviano.dto.input;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class SolicitudInputDTO {
    private Long idSolicitud;
    private String descripcion;
    private HechoInputDTO hecho;
    private String estado;
    private Long idUsuarioDenunciante;
    private String nombreDenunciante;
}