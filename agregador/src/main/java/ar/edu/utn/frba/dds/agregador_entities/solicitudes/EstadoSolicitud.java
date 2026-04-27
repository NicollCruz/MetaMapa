package ar.edu.utn.frba.dds.agregador_entities.solicitudes;

import ar.edu.utn.frba.dds.usuarios_entities.usuarios.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
@Embeddable
@Data
@NoArgsConstructor
public class EstadoSolicitud
{
    @Enumerated(EnumType.STRING)
    private Estado estado;

    @Column(name = "id_admin_responsable")
    private Long administradorResponsable;

    @Column(name = "fecha_modificacion")
    private LocalDate fechaDeModificacion;

    public EstadoSolicitud(Estado estado) {
        this.estado = estado;
        this.fechaDeModificacion = LocalDate.now();
    }

    public void cambiarAAceptado(Usuario administrador)
    {
        estado = Estado.APROBADO;
        fechaDeModificacion = LocalDate.now();
        administradorResponsable = administrador.getIdentificador();
    }

    public void cambiarARechazado(Usuario administrador)
    {
        estado = Estado.RECHAZADO;
        fechaDeModificacion = LocalDate.now();
        administradorResponsable = administrador.getIdentificador();
    }

    public void rechazarPorSpam()
    {
        estado = Estado.RECHAZADOSPAM;
        fechaDeModificacion = LocalDate.now();
    }

}
