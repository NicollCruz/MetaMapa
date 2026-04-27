package ar.utn.ba.ddsi.clienteLiviano.dto.input;

import ar.utn.ba.ddsi.clienteLiviano.dto.EstadoHecho;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDate;

@Data
public class HechoInputDTO {
        private String idHecho;
        private String titulo;
        private String descripcion;
        private String categoria;
        private Double latitud;
        private Double longitud;
        private LocalDate fechaAcontecimiento;
        private LocalDate fechaModificacion;
        private String tipoMultimedia;
        private String contenidoMultimedia; // A CONTEMPLAR A FUTURO en el filesystem
        private Long idUsuario;
        private String nombreUsuario;
        private String nombreFuente;
        private String nombreCiudad;
        private String nombreProvincia;

        // Opcional para panel contribuyente
        @JsonProperty("estadoNombre")
        private EstadoHecho estado;
        private boolean editable;
        private int diasRestantesEdicion;
        private String idOrigen;
        private String contenidoMultimediaPath; //NOTE: para el caso de la pantalla de panel de usuario. Es un parche ya que el nombre no coincide con contenidoMultimedia y no quería romper todo
        private String sugerencia;
}