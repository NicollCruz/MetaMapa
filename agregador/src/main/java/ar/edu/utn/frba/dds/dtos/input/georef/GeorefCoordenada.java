package ar.edu.utn.frba.dds.dtos.input.georef;

import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class GeorefCoordenada {
    private Double lat;
    private Double lon;
}