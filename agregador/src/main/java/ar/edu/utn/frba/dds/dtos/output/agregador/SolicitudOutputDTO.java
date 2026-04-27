package ar.edu.utn.frba.dds.dtos.output.agregador;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class SolicitudOutputDTO{
    private Long idSolicitud;
    private String descripcion;
    private HechoOutputDTO hecho;
    private String estado;
    private Long idUsuarioDenunciante;
    private String nombreDenunciante;
}