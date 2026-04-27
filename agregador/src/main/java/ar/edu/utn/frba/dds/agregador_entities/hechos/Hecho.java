package ar.edu.utn.frba.dds.agregador_entities.hechos;

import ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos.IAlgoritmoDeConsenso;
import ar.edu.utn.frba.dds.agregador_entities.solicitudes.Estado;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "Hecho")
public class Hecho
{
    // Datos inherentes del hecho
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long identificador;

    @Column(name = "idOrigen") //porque los de fuente estática no tienen
    private Long idOrigen; // NOTE: identificador de la fuente de origen

    @Column(name = "titulo", nullable = false)
    private String titulo;

    @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "categoriaId", nullable = false)
    private Long categoriaId;

    @Column(name = "latitud")
    private Double latitud;

    @Column(name = "longitud")
    private Double longitud;

    @Column(name = "ciudadId", nullable = false)
    private Long ciudadId;

    @Column(name = "fechaAcontecimiento", nullable = false)
    private LocalDate fechaAcontecimiento;

    @Column(name = "fechaCarga", nullable = false)
    private LocalDateTime fechaCarga;

    @Column(name = "fechaDeModificacion")
    private LocalDate fechaDeModificacion;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "contenido_multimedia_id")
    private ContenidoMultimedia contenidoMultimedia; // A CONTEMPLAR A FUTURO

    // Datos administrativos.
    @Column(name = "propietarioId")
    private Long propietarioId;

    @Enumerated(EnumType.STRING)
    private Fuente fuenteOrigen;

    @Column(name = "Nombre de la fuente")
    private String nombreFuente; // NOTE: Nombre de la fuente -> Por ejemplo: nombre de la proxy de la que viene o nombre de la csv de origen

    @OneToMany(mappedBy = "hecho", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<ModificacionHecho> modificaciones;

    @Column(name = "administradorAceptorId")
    private Long administradorAceptorId;

    @ElementCollection
    @CollectionTable(name = "etiquetasIds",
            joinColumns = @JoinColumn(name = "hechoId", referencedColumnName = "identificador"))
    private List<Long> etiquetaIds; //Cosa del administrador

    @Column(name = "cantidadDeCambios")
    private Long cantidadDeCambios;

    @Column(name = "oculto", nullable = false)
    private Boolean oculto;

    public Hecho(Long idOrigen,
                 String titulo,
                 String descripcion,
                 Long categoriaId,
                 Double latitud,
                 Double longitud,
                 Long ciudadId,
                 LocalDate fechaAcontecimiento,
                 LocalDateTime fechaCarga,
                 LocalDate fechaDeModificacion,
                 ContenidoMultimedia contenidoMultimedia,
                 Fuente fuenteOrigen,
                 String nombreFuente,
                 Long propietarioId,
                 //List<ModificacionHecho> modificaciones,
                 Long administradorAceptorId
    ) {
        this.idOrigen = idOrigen;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoriaId = categoriaId;
        this.latitud = latitud;
        this.longitud = longitud;
        this.ciudadId = ciudadId;
        this.fechaAcontecimiento = fechaAcontecimiento;
        this.fechaCarga = fechaCarga;
        this.fechaDeModificacion = fechaDeModificacion;
        this.contenidoMultimedia = contenidoMultimedia;
        this.fuenteOrigen = fuenteOrigen;
        this.nombreFuente = nombreFuente;
        this.propietarioId = propietarioId;
        this.administradorAceptorId = administradorAceptorId;
    }

    public ModificacionHecho primeraModificacion()
    {
        ModificacionHecho toRet = new ModificacionHecho(1L,
                this.titulo,
                this.descripcion,
                this.categoriaId,
                this.latitud,this.longitud,
                this.ciudadId,
                this.fechaAcontecimiento);
        toRet.setEstado(Estado.PENDIENTE);
        toRet.setFechaConfirmacion(this.fechaCarga);
        toRet.setAdministradorAceptorId(this.administradorAceptorId);
        return toRet;
    }

    public void ocultar (){
        this.setOculto(true);
    }

    public Boolean esIgualPorAtributosClave(Hecho anteriorHecho, Hecho nuevoHecho) {
        if (nuevoHecho == null) return false;

        return Objects.equals(anteriorHecho.getTitulo(),nuevoHecho.getTitulo()) &&
                Objects.equals(anteriorHecho.getDescripcion(),nuevoHecho.getDescripcion()) &&
                Objects.equals(anteriorHecho.getCategoriaId(),nuevoHecho.getCategoriaId()) &&
                Objects.equals(anteriorHecho.getLatitud(),nuevoHecho.getLatitud()) &&
                Objects.equals(anteriorHecho.getLongitud(),nuevoHecho.getLongitud()) &&
                Objects.equals(anteriorHecho.getFechaAcontecimiento(),nuevoHecho.getFechaAcontecimiento());
    }

    public Boolean mismoHecho(Long idOrigen, Fuente nombreFuente) {
        return this.getIdOrigen().equals(idOrigen) && this.getFuenteOrigen().equals(nombreFuente);
    }

    public void vaciarModificaciones() {
        this.modificaciones.clear();
    }

    public void inicializarLista() {
        this.modificaciones = new ArrayList<>();
    }

    public Boolean mismaFuente(Hecho existente, Hecho nuevoHecho) {
        return existente.getFuenteOrigen().equals(nuevoHecho.getFuenteOrigen())
                && existente.getNombreFuente().equals(nuevoHecho.getNombreFuente());
    }
}

