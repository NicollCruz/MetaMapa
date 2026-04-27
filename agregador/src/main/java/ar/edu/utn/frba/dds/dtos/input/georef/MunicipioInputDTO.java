package ar.edu.utn.frba.dds.dtos.input.georef;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class MunicipioInputDTO {
    @JsonProperty("centroide")
    private GeorefCoordenada centroide;
    private String id;
    private String nombre;
    private GeorefProvinciaDTO provincia;

}
