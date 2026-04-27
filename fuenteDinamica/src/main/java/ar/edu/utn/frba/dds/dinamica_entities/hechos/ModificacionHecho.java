package ar.edu.utn.frba.dds.dinamica_entities.hechos;

import ar.edu.utn.frba.dds.exceptionHandler.DomainValidationException;
import ar.edu.utn.frba.dds.exceptionHandler.ServiceValidationException;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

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

    @Column(name = "nuevaDescripcion")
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

    public ModificacionHecho(Hecho hecho,
                             String nuevoTitulo,
                             String nuevaDescripcion,
                             Long nuevaCategoriaId,
                             Double nuevaLatitud,
                             Double nuevaLongitud,
                             Long nuevaCiudadId,
                             LocalDate nuevaFechaAcontecimiento)
    {
        this.hecho = hecho;
        this.nuevoTitulo = nuevoTitulo;
        this.nuevaDescripcion = nuevaDescripcion;
        this.nuevaCategoriaId = nuevaCategoriaId;
        this.nuevaLatitud = nuevaLatitud;
        this.nuevaLongitud = nuevaLongitud;
        this.nuevaCiudadId = nuevaCiudadId;
        this.nuevaFechaAcontecimiento = nuevaFechaAcontecimiento;
        this.estado = Estado.PENDIENTE;
    }

    public void agregarMultimedia(ContenidoMultimedia contenidoMultimedia)
    {
        this.nuevaMultimedia = contenidoMultimedia;
    }

    public void aceptar(Long administradorAceptorId)
    {
        this.estado = Estado.APROBADO;
        this.fechaConfirmacion = LocalDateTime.now();
        this.administradorAceptorId = administradorAceptorId;
        this.hecho.modificarHecho(this);
    }

    public void rechazar(Long administradorAceptorId)
    {
        this.estado = Estado.RECHAZADO;
        this.fechaConfirmacion = LocalDateTime.now();
        this.administradorAceptorId = administradorAceptorId;
    }

    public void aceptarConSugerencia(String mensaje, Long administradorAceptorId)
    {
        this.estado = Estado.SUGERENCIA;
        this.fechaConfirmacion = LocalDateTime.now();
        this.administradorAceptorId = administradorAceptorId;
        this.sugerencia = mensaje;
        this.hecho.modificarHecho(this);
    }
}
