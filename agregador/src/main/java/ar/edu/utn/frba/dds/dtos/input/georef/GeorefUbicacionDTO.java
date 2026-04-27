package ar.edu.utn.frba.dds.dtos.input.georef;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class GeorefUbicacionDTO {

        private GeorefProvinciaDTO provincia;
        private GeorefDepartamentoDTO departamento; // creo que corresponde a ciudad
        private GeorefMunicipioDTO municipio;
        private Double lat;
        private Double lon;
        private List<ParametroDTO> parametros;
    }
 //TODO en el caso de querer barrio

/*    public class Municipio {
        private String id;
        private String nombre;
    }
*/

