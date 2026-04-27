package ar.edu.utn.frba.dds.models.dtos.input;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HechoProxyInputDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private double latitud;
    private double longitud;
    private LocalDateTime fecha_hecho; //fecha de acontecimiento
    private LocalDateTime created_at; //fecha de carga
    private LocalDateTime updated_at; //fecha de modificacion
}
