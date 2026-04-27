package ar.edu.utn.frba.dds.models.dtos.input;

import lombok.Data;

@Data
public class SolicitudMetaMapaInputDTO {
    private Long identificador;
    private String descripcion;
    private UsuarioInputDTO usuarioResponsable;
    private HechoMetaMapaInputDTO hecho;
}