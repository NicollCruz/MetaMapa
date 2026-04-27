package ar.edu.utn.frba.dds.agregador_entities.hechos;

import ar.edu.utn.frba.dds.agregador_entities.solicitudes.Estado;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "ModificacionHecho")
public class ModificacionHecho
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long identificador;

    // Sirve para ver el numero de cambio del hecho, por ejemplo, de ser 4, quiere decir que es el 4to cambio realizado
    @Column(name = "numeroDeCambio")
    private Long numeroDeCambio; // NOTE: este valor es seteado por el hecho al agregarle el cambio

    // Información para el cambio de hecho
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hechoId")
    private Hecho hecho;

    @Column(name = "nuevoTitulo")
    private String nuevoTitulo;

    @Column(name = "nuevaDescripcion", columnDefinition = "TEXT")
    private String nuevaDescripcion;

    @Column(name = "nuevaCategoriaId")
    private Long nuevaCategoriaId;

    @Column(name = "nuevaLatitud")
    private Double nuevaLatitud;

    @Column(name = "nuevaLongitud")
    private Double nuevaLongitud;

    @Column(name = "nuevaCiudadID")
    private Long nuevaCiudadId;

    @Column(name = "nuevaFechaAcontecimiento")
    private LocalDate nuevaFechaAcontecimiento;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "contenido_multimedia_id")
    private ContenidoMultimedia nuevaMultimedia;

    // Información administrativa
    @Enumerated(EnumType.STRING)
    private Estado estado;

    @Column(name = "fechaConfirmacion")
    private LocalDateTime fechaConfirmacion;

    @Column(name = "administradorAceptorId")
    private Long administradorAceptorId;

    @Column(name = "sugerencia", columnDefinition = "TEXT")
    private String sugerencia;

    public ModificacionHecho(Long numeroDeCambio,
                             String nuevoTitulo,
                             String nuevaDescripcion,
                             Long nuevaCategoriaId,
                             Double nuevaLatitud,
                             Double nuevaLongitud,
                             Long nuevaCiudadId,
                             LocalDate nuevaFechaAcontecimiento,
                             String nuevoTipoMultimedia,
                             String nuevaMultimediaPath,
                             String estado,
                             LocalDateTime fechaConfirmacion,
                             Long administradorAceptorId,
                             String sugerencia)
    {
        ContenidoMultimedia nuevaMultimedia = new ContenidoMultimedia(nuevoTipoMultimedia, nuevaMultimediaPath);

        Estado nuevoEstado = switch (estado.toUpperCase()) {
            case "PENDIENTE" -> Estado.PENDIENTE;
            case "APROBADO" -> Estado.APROBADO;
            case "RECHAZADO" -> Estado.RECHAZADO;
            case "SUGERENCIA" -> Estado.SUGERENCIA;
            case "RECHAZADOSPAM" -> Estado.RECHAZADOSPAM;
            default -> throw new IllegalArgumentException("Tipo de fuente desconocido: " + estado);
        };

        this.numeroDeCambio = numeroDeCambio;
        this.nuevoTitulo = nuevoTitulo;
        this.nuevaDescripcion = nuevaDescripcion;
        this.nuevaCategoriaId = nuevaCategoriaId;
        this.nuevaLatitud = nuevaLatitud;
        this.nuevaLongitud = nuevaLongitud;
        this.nuevaCiudadId = nuevaCiudadId;
        this.nuevaFechaAcontecimiento = nuevaFechaAcontecimiento;
        this.nuevaMultimedia = nuevaMultimedia;
        this.estado = nuevoEstado;
        this.fechaConfirmacion = fechaConfirmacion;
        this.administradorAceptorId = administradorAceptorId;
        this.sugerencia = sugerencia;
    }

    public ModificacionHecho(
                            Long numeroDeCambio,
                            String nuevoTitulo,
                             String nuevaDescripcion,
                             Long nuevaCategoriaId,
                             Double nuevaLatitud,
                             Double nuevaLongitud, Long nuevaCiudadId,
                             LocalDate nuevaFechaAcontecimiento) {
        this.numeroDeCambio = numeroDeCambio;
        this.nuevoTitulo = nuevoTitulo;
        this.nuevaDescripcion = nuevaDescripcion;
        this.nuevaCategoriaId = nuevaCategoriaId;
        this.nuevaLatitud = nuevaLatitud;
        this.nuevaLongitud = nuevaLongitud;
        this.nuevaCiudadId = nuevaCiudadId;
        this.nuevaFechaAcontecimiento = nuevaFechaAcontecimiento;
    }
}
