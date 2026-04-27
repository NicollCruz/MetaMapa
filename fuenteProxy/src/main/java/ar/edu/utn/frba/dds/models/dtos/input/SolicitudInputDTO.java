package ar.edu.utn.frba.dds.models.dtos.input;


import lombok.Data;

@Data
public class SolicitudInputDTO {

    private Long identificador;
    private String descripcion;
    private Long identificadorHecho;
}