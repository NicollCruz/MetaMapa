package ar.edu.utn.frba.dds.entities.dtos.input;

import lombok.Data;

@Data
public class SolicitudInputDTO {
    private Long idSolicitud;
    private String descripcion;
    private String estado;

    public SolicitudInputDTO(Long idSolicitud, String descripcion, String estado)
    {
        this.idSolicitud = idSolicitud;
        this.descripcion = descripcion;
        this.estado = estado;
    }
}
