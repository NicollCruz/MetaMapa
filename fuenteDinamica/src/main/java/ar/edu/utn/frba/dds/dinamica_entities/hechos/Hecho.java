package ar.edu.utn.frba.dds.dinamica_entities.hechos;

import ar.edu.utn.frba.dds.exceptionHandler.DomainValidationException;
import ar.edu.utn.frba.dds.usuarios_entities.usuarios.Usuario;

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

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Hecho")
public class Hecho
{
    // Datos inherentes del hecho
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long identificador;

    @Column(name = "titulo", nullable = false)
    private String titulo;

    @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "categoriaId", nullable = false)
    private Long categoriaId;

    @Column(name = "latitud", nullable = false)
    private Double latitud;

    @Column(name = "longitud", nullable = false)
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

    @OneToMany(mappedBy = "hecho", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<ModificacionHecho> modificaciones;

    @Column(name = "aceptada",  nullable = false)
    private Boolean aceptada;

    @Column(name = "administradorAceptorId")
    private Long administradorAceptorId;

    @ElementCollection
    @CollectionTable(name = "etiquetasIds", joinColumns = @JoinColumn(name = "hechoId", referencedColumnName = "identificador"))
    private List<Long> etiquetaIds; //Cosa del administrador

    @Column(name = "cantidadDeCambios")
    private Long cantidadDeCambios;

    @Column(name = "oculto", nullable = false)
    private Boolean oculto;

    public Hecho(String titulo,
                 String descripcion,
                 Long categoriaId,
                 Double latitud,
                 Double longitud,
                 Long ciudadId,
                 LocalDate fechaAcontecimiento,
                 Long propietarioId)
    {
        if( titulo.length() < 3)
        {
            throw new DomainValidationException("El titulo debe tener al menos 3 caracters.");
        }
        this.titulo = titulo;

        if( descripcion.length() < 5)
        {
            throw new DomainValidationException("La descripción debe tener al menos 5 caracters.");
        }

        this.descripcion = descripcion;
        this.categoriaId = categoriaId;

        //NOTE: definimos valores de las coordenadas
        if( existeCoordenadas(latitud, longitud) )
        {
            this.latitud = latitud;
            this.longitud = longitud;
        }
        else
        {
            this.latitud = 0.0;
            this.longitud = 0.0;
        }

        if( fechaAcontecimiento.isAfter(LocalDate.now()) )
        {
            throw new DomainValidationException("La fecha de acontecimiento no puede ser futura");
        }
        this.fechaAcontecimiento = fechaAcontecimiento;

        // Gestión administrativa.
        this.propietarioId = Objects.requireNonNullElse(propietarioId, -1L); //NOTE: Si no se pasa un id, entonces se asume que se trata de un anónimo sin loguear
        this.ciudadId = ciudadId;
        this.fuenteOrigen = Fuente.DINAMICA;
        this.fechaCarga = LocalDateTime.now();
        this.etiquetaIds = new ArrayList<>();
        this.aceptada = false;
        this.oculto = false;
        this.cantidadDeCambios = 0L;
        this.modificaciones = new ArrayList<>();
        this.agregarModificacion(this.primeraModificacion());
    }

    public void agregarMultimedia(ContenidoMultimedia contenidoMultimedia)
    {
        this.contenidoMultimedia = contenidoMultimedia;
        ModificacionHecho modificacionHecho = this.obtenerPrimeraModificacion();
        modificacionHecho.setNuevaMultimedia(contenidoMultimedia);
    }

    // Versión original del hecho - Se busca tener trazabilidad teniendo todas las formas del hecho.
    public ModificacionHecho primeraModificacion()
    {
        ModificacionHecho toRet = new ModificacionHecho(this, this.titulo,
                this.descripcion,this.categoriaId,this.latitud, this.longitud,
                this.ciudadId, this.fechaAcontecimiento);
        toRet.setEstado(Estado.PENDIENTE);
        toRet.setFechaConfirmacion(this.fechaCarga);
        return toRet;
    }

    private ModificacionHecho obtenerUltimaModificacion(){
        return this.modificaciones.get(this.modificaciones.size()-1);
    }


    private ModificacionHecho obtenerPrimeraModificacion()
    {
        return this.modificaciones.get(modificaciones.size()-1);
    }

    public void aceptarHecho(Long administradorId)
    {
        ModificacionHecho primeraModificacion = this.obtenerPrimeraModificacion();
        validarAceptacionAnterior(primeraModificacion.getEstado());
        this.aceptada = true;
        this.administradorAceptorId = administradorId;
        primeraModificacion.setAdministradorAceptorId(administradorId);
        primeraModificacion.setEstado(Estado.APROBADO);
    }

    public void rechazarHecho(Long administradorId)
    {
        ModificacionHecho primeraModificacion = this.obtenerPrimeraModificacion();
        validarAceptacionAnterior(primeraModificacion.getEstado());
        this.aceptada = false;
        this.administradorAceptorId = administradorId;
        primeraModificacion.setAdministradorAceptorId(administradorId);
        primeraModificacion.setEstado(Estado.RECHAZADO);
    }

    private void validarAceptacionAnterior(Estado estado)
    {
        switch(estado)
        {
            case APROBADO -> throw new DomainValidationException("¡El hecho ya fue aceptado!");
            case RECHAZADO -> throw new DomainValidationException("¡El hecho ya fue rechazado!");
        }
    }

    public String obtenerSugerencia() {
        if( estadoActual()  != Estado.SUGERENCIA )
        {
            throw new DomainValidationException("El hecho no tiene sugerencia adjunta");
        }
        return obtenerPrimeraModificacion().getSugerencia();
    }

    public Boolean fueRechazada()
    {
        ModificacionHecho primeraModificacion = this.obtenerPrimeraModificacion();
        return primeraModificacion.getEstado() == Estado.RECHAZADO;
    }

    public Boolean esPropietario(Long propietarioId)
    {
        return Objects.equals(this.propietarioId, propietarioId);
    }

    public void validarPropietario(Long propietarioId)
    {
        if( !(esPropietario(propietarioId)) )
        {
            throw new DomainValidationException("¡El usuario no es propietario del hecho!");
        }
    }

    //es modificable si no pasaron 7 dias de su creacion
    public boolean esModificable() {
        return fechaCarga.plusDays(7).isAfter(LocalDateTime.now());
    }

    public void validarPlazoModificacion()
    {
        if( !(esModificable()) )
        {
            throw new DomainValidationException("¡Este hecho ya no se puede modificar!");
        }
    }

    public void agregarModificacion(ModificacionHecho modificacionPendiente)
    {
        this.cantidadDeCambios++;
        modificacionPendiente.setNumeroDeCambio(this.cantidadDeCambios);
        this.modificaciones.add(modificacionPendiente);
    }

    public void modificarHecho(ModificacionHecho modificacionPendiente)
    {
        if (modificacionPendiente.getNuevoTitulo() != null) this.titulo = modificacionPendiente.getNuevoTitulo();
        if (modificacionPendiente.getNuevaDescripcion() != null) this.descripcion = modificacionPendiente.getNuevaDescripcion();
        if (modificacionPendiente.getNuevaCategoriaId() != null) this.categoriaId = modificacionPendiente.getNuevaCategoriaId();
        if (modificacionPendiente.getNuevaLatitud() != null) this.latitud = modificacionPendiente.getNuevaLatitud();
        if (modificacionPendiente.getNuevaLongitud() != null) this.longitud = modificacionPendiente.getNuevaLongitud();
        if(modificacionPendiente.getNuevaCiudadId() != null) this.ciudadId = modificacionPendiente.getNuevaCiudadId();
        if (modificacionPendiente.getNuevaFechaAcontecimiento() != null) this.fechaAcontecimiento = modificacionPendiente.getNuevaFechaAcontecimiento();
        this.fechaDeModificacion = LocalDate.now();
    }

    public Estado estadoActual()
    {
        if( estaPendiente() ) {
            return Estado.PENDIENTE;
        } else {
            if( tieneModificaciones() ) {
                return Estado.MODIFICACION_PENDIENTE;
            }
            return obtenerPrimeraModificacion().getEstado();
        }
    }

    private Boolean estaPendiente(){
        if( this.modificaciones.size() == 1 )
        {
            return obtenerPrimeraModificacion().getEstado() == Estado.PENDIENTE;
        }
        return false;
    }


    public Boolean tieneModificaciones() {
        return modificaciones.stream().anyMatch(m ->m.getEstado() == Estado.PENDIENTE);
    }

    public ModificacionHecho obtenerModificacion(Long modificacionId)
    {
        ModificacionHecho ret = this.modificaciones.stream().filter(m -> Objects.equals(m.getIdentificador(), modificacionId)).
                findFirst().orElse(null);
        if( Objects.isNull(ret) )
        {
            throw new DomainValidationException("¡Esta modificación no pertenece a este hecho!");
        }
        return ret;
    }

    public void agregarEtiqueta(Long etiquetaId)
    {
        this.etiquetaIds.add(etiquetaId);
    }

    public boolean esIgualPorAtributosClave(Hecho otro) {
        if (otro == null) return false;

        return Objects.equals(this.titulo, otro.titulo) &&
                Objects.equals(this.descripcion, otro.descripcion) &&
                Objects.equals(this.categoriaId, otro.categoriaId) &&
                Objects.equals(this.latitud, otro.latitud) &&
                Objects.equals(this.longitud, otro.longitud) &&
                Objects.equals(this.fechaAcontecimiento, otro.fechaAcontecimiento);
    }

    private void definirValorDefaultCoordenadas(Double latitud, Double longitud){
        if( !existeCoordenadas(latitud, longitud) )
        {
            this.latitud = 0.0;
            this.longitud = 0.0;
        }
        else
        {
            this.latitud = latitud;
            this.longitud = longitud;
        }
    }

    private boolean existeCoordenadas(Double latitud, Double longitud)
    {
        return Objects.nonNull(latitud) && Objects.nonNull(longitud);
    }

}
