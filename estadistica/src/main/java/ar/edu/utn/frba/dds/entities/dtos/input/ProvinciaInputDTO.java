package ar.edu.utn.frba.dds.entities.dtos.input;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

//Para Georef
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class ProvinciaInputDTO {
    private Ubicacion ubicacion;
    private Parametros parametros;

    @Data
    public static class Ubicacion {
        private Provincia provincia;

        @Data
        public static class Provincia {
            private String id;
            private String nombre;
        }
    }

    @Data
    public static class Parametros {
        private Double latitud;
        private Double longitud;
    }
}
