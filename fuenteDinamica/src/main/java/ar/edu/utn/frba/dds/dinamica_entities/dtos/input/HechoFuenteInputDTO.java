package ar.edu.utn.frba.dds.dinamica_entities.dtos.input;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HechoFuenteInputDTO { //NOTE: DINAMICA
    private Long idOrigen; //
    private String titulo;
    private String descripcion;
    private Long categoriaId;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private Long ciudadId;
    private LocalDate fechaAcontecimiento;
    private LocalDateTime fechaCarga;
    private LocalDate fechaModificacion;
    private String tipoMultimedia;
    private String contenidoMultimediaPath;

    private Long propietarioId;
    private String fuente;
    private String tipo;
    private List<ModificacionFuenteInputDTO> modificaciones;
    private Long administradorAceptorId;
    private Long cantidadModificaciones;
    private String estadoNombre;
    private String sugerencia;
}

