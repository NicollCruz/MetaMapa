package ar.edu.utn.frba.dds.models.entities.hechos;

//import ar.edu.utn.frba.dds.models.entities.solicitudes.Estado;
//import ar.edu.utn.frba.dds.models.entities.usuarios.Usuario;
import lombok.Data;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;

@Data
public class ModificacionHecho
{
    // Identificador de la modificación
    private static final AtomicLong idGenerator = new AtomicLong(1);
    private Long identificadorModificacionHecho;

    // Información para el cambio de hecho
    private Long identificadorHecho;
    private String nuevoTitulo;
    private String nuevaDescripcion;
    private Categoria nuevaCategoria;
    private Double nuevaLatitud;
    private Double nuevaLongitud;
    private LocalDate nuevaFechaAcontecimiento;
    private ContenidoMultimedia nuevaMultimedia;

//    // Información administrativa TODO: modelar otro modificarHechoDTO??
//    private Estado estado;
//    private LocalDate fechaConfirmacion;
//    private Usuario administradorAceptor;
//    private String sugerencia;
//
//    public ModificacionHecho(Long identificadorHecho,
//                             String nuevoTitulo,
//                             String nuevaDescripcion,
//                             Categoria nuevaCategoria,
//                             Double nuevaLatitud,
//                             Double nuevaLongitud,
//                             LocalDate nuevaFechaAcontecimiento,
//                             ContenidoMultimedia nuevaMultimedia)
//    {
//        this.identificadorModificacionHecho = idGenerator.getAndIncrement() ;
//        this.identificadorHecho = identificadorHecho;
//        this.nuevoTitulo = nuevoTitulo;
//        this.nuevaDescripcion = nuevaDescripcion;
//        this.nuevaCategoria = nuevaCategoria;
//        this.nuevaLatitud = nuevaLatitud;
//        this.nuevaLongitud = nuevaLongitud;
//        this.nuevaFechaAcontecimiento = nuevaFechaAcontecimiento;
//        this.nuevaMultimedia = nuevaMultimedia;
//        this.estado = Estado.PENDIENTE;
//    }
//
//    public void aceptar(Usuario administradorAceptor)
//    {
//        this.estado = Estado.APROBADO;
//        this.fechaConfirmacion = LocalDate.now();
//        this.administradorAceptor = administradorAceptor;
//    }
//
//    public void rechazar(Usuario administradorAceptor)
//    {
//        this.estado = Estado.RECHAZADO;
//        this.fechaConfirmacion = LocalDate.now();
//        this.administradorAceptor = administradorAceptor;
//    }
//
//    public void aceptarConSugerencia(String mensaje ,Usuario administradorAceptor)
//    {
//        this.estado = Estado.SUGERENCIA;
//        this.fechaConfirmacion = LocalDate.now();
//        this.administradorAceptor = administradorAceptor;
//        this.sugerencia = mensaje;
//    }
}
