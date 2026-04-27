package ar.edu.utn.frba.dds.models.dtos.input;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HechoFuenteInputDTO {
    private Long idOrigen; //
    private String titulo;
    private String descripcion;
    private Long categoriaId; // NULL
    private String categoria;
    private Double latitud;
    private Double longitud;
    private Long ciudadId; // NULL
    private LocalDate fechaAcontecimiento;
    private LocalDateTime fechaCarga;
    private LocalDate fechaModificacion; // NULL
    private String tipoMultimedia; // NULL
    private String contenidoMultimediaPath; // NULL

    private Long propietarioId; // NULL
    private String fuente;
    private String tipo;
    private List<ModificacionFuenteInputDTO> modificaciones; // NULL
    private Long administradorAceptorId; // NULL


    public HechoFuenteInputDTO(Long identificador, String titulo, String descripcion,
                               String nombreCategoria, Double latitud, Double longitud,
                               String nombre, LocalDate fechaAcontecimiento) {
        this.idOrigen = identificador;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = nombreCategoria;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fechaAcontecimiento = fechaAcontecimiento;
        this.tipo = nombre;

        this.fechaCarga = LocalDateTime.now();
        this.fechaModificacion = fechaCarga.toLocalDate();
        this.fuente = "ESTATICA";
    }
}

