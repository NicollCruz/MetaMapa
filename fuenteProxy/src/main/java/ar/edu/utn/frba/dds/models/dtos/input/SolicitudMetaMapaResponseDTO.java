package ar.edu.utn.frba.dds.models.dtos.input;

import lombok.Data;

import java.time.LocalDate;

@Data
public class SolicitudMetaMapaResponseDTO {
    private Long identificador;
    private String estado;
    private String mensaje;
    private LocalDate fechaCreacion;
}