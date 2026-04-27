package ar.edu.utn.frba.dds.models.entities.hechos;


import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
public class Hecho
{
    // Datos inherentes del hecho
    private Long identificador;
    private String titulo;
    private String descripcion;
    private Categoria categoria;
    private Double latitud;
    private Double longitud;
    private LocalDate fechaAcontecimiento;
    private LocalDate fechaCarga;
    private LocalDate fechaDeModificacion;
    private Boolean aceptada;
//    private ContenidoMultimedia contenidoMultimedia; // A CONTEMPLAR A FUTURO
//    private Usuario propietario;
//    private Fuente fuenteOrigen;
//    private List<ModificacionHecho> modificaciones;

//    private Usuario administradorAceptor;
//    private List<Etiqueta> etiquetas;
//    private Boolean oculto; //para solicitud aprobada

    public Hecho(String titulo,
                 String descripcion,
                 Categoria categoria,
                 Double latitud,
                 Double longitud,
                 LocalDate fechaAcontecimiento,
                 ContenidoMultimedia contenidoMultimedia)
//                 Usuario propietario)
    {
        this.identificador = IdHecho.obtenerNuevaId();//TODO: preguntar
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fechaAcontecimiento = fechaAcontecimiento;
//        this.contenidoMultimedia = contenidoMultimedia;
//        this.propietario = propietario;
//        this.fuenteOrigen = fuenteOrigen;

        this.fechaCarga = LocalDate.now();
//        this.etiquetas = new ArrayList<>();
//        this.aceptada = false;
//        this.modificaciones = new ArrayList<>();
//        modificaciones.add(this.primeraModificacion());
    }
    //La version original del hecho, asi guardamos un historial de cambios
//    public ModificacionHecho primeraModificacion()
//    {
//        ModificacionHecho toRet = new ModificacionHecho(this.identificador,this.titulo,this.descripcion,this.categoria,this.latitud,this.longitud,this.fechaAcontecimiento,this.contenidoMultimedia);
//        toRet.setEstado(Estado.PENDIENTE);
//        toRet.setFechaConfirmacion(this.fechaCarga);
//        toRet.setAdministradorAceptor(this.administradorAceptor);
//        return toRet;
//    }
//
//    //es modificable si no pasaron 7 dias de su creacion
//    public boolean esModificable() {
//        return fechaCarga.plusDays(7).isAfter(LocalDate.now());
//    }
//
//    public Hecho(String titulo, String descripcion, Categoria categoria, Double latitud, Double longitud, LocalDate fechaAcontecimiento) {
//        this.titulo = titulo;
//        this.descripcion = descripcion;
//        this.categoria = categoria;
//        this.latitud = latitud;
//        this.longitud = longitud;
//        this.fechaAcontecimiento = fechaAcontecimiento;
//    }
//
//    public void aceptarHecho(Usuario administrador)
//    {
//        this.aceptada = true;
//        this.administradorAceptor = administrador;
//    }
//    public void rechazarHecho(Usuario administrador)
//    {
//        this.aceptada = false;
//        this.administradorAceptor = administrador;
//    }
//
//    public void ocultar (){
//        this.setOculto(true);
//    }
//
//    public void agregarEtiqueta(Etiqueta etiqueta)
//    {
//        this.etiquetas.add(etiqueta);
//    }
//
//
//    public void modificarHecho(ModificacionHecho modificacionPendiente)
//    {
//
//        if (modificacionPendiente.getIdentificadorHecho() != null) this.titulo = modificacionPendiente.getNuevoTitulo();
//        if (modificacionPendiente.getNuevaDescripcion() != null) this.descripcion = modificacionPendiente.getNuevaDescripcion();
//        if (modificacionPendiente.getNuevaCategoria() != null) this.categoria = modificacionPendiente.getNuevaCategoria();
//        if (modificacionPendiente.getNuevaLatitud() != null) this.latitud = modificacionPendiente.getNuevaLatitud();
//        if (modificacionPendiente.getNuevaLongitud() != null) this.longitud = modificacionPendiente.getNuevaLongitud();
//        if (modificacionPendiente.getNuevaFechaAcontecimiento() != null) this.fechaAcontecimiento = modificacionPendiente.getNuevaFechaAcontecimiento();
//        if (modificacionPendiente.getNuevaMultimedia() != null) this.contenidoMultimedia = modificacionPendiente.getNuevaMultimedia();
//
//        modificaciones.add(modificacionPendiente);
//    }
//
//    public Boolean esPropietario(Usuario propietario)
//    {
//        return this.propietario == propietario;
//    }
//
//    public Boolean fueAceptado()
//    {
//        return aceptada;
//    }
//
//    public boolean esIgualPorAtributosClave(Hecho otro) {
//        if (otro == null) return false;
//
//        return Objects.equals(this.titulo, otro.titulo) &&
//                Objects.equals(this.descripcion, otro.descripcion) &&
//                Objects.equals(this.categoria, otro.categoria) &&
//                Objects.equals(this.latitud, otro.latitud) &&
//                Objects.equals(this.longitud, otro.longitud) &&
//                Objects.equals(this.fechaAcontecimiento, otro.fechaAcontecimiento);
//    }

}
