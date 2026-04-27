package ar.edu.utn.frba.dds.agregador_entities.solicitudes;

import ar.edu.utn.frba.dds.ExceptionHandlers.DomainValidationException;
import ar.edu.utn.frba.dds.agregador_entities.detector_spam.DetectorDeSpam;
import ar.edu.utn.frba.dds.agregador_entities.detector_spam.IDetectorDeSpam;
import ar.edu.utn.frba.dds.usuarios_entities.usuarios.Usuario;
import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "solicitud")
@Data
public class Solicitud
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long identificador;

    @Column(name = "descripcion", nullable = false, columnDefinition = "LONGTEXT")
    private String descripcion;

    @Column(name = "usuario_id")
    private Long contribuyente; // NOTE: De ser -1L se considera que fue un visualizador

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hecho_id")
    private Hecho hecho;

    @Column(name = "oculto",nullable = false)
    private Boolean oculto;

    @Embedded
    private EstadoSolicitud estado;


    public Solicitud(String descripcion, Long contribuyente, Hecho hecho) {
        agregarDescripcion(descripcion);
        this.contribuyente = contribuyente;
        this.hecho = hecho;
        this.oculto = false;
        this.estado = new EstadoSolicitud(Estado.PENDIENTE);
    }

    public void agregarDescripcion(String descripcion)
    {
        validarDescripcion(descripcion);
        this.descripcion = descripcion;
    }

    public void aceptarSolicitud(Usuario administrador)
    {
        estado.cambiarAAceptado(administrador);
    }

    public void rechazarSolicitud(Usuario administrador)
    {
        estado.cambiarARechazado(administrador);
    }

    public void rechazarSolicitud(){
        this.estado.rechazarPorSpam();
    }

    public void validarDescripcion(String descripcion)
    {
        if (descripcion.length() < 500) {
            throw new DomainValidationException("La descripcion debe tener un mínimo de 500 caracteres.");
        }
    }

    public void ocultar()
    {
        this.setOculto(true);
    }
}
