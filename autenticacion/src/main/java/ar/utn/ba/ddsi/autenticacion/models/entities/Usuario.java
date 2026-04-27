package ar.utn.ba.ddsi.autenticacion.models.entities;

import ar.utn.ba.ddsi.autenticacion.models.entities.usuarios.ModoNavegacion;
import ar.utn.ba.ddsi.autenticacion.models.entities.usuarios.Permiso;
import ar.utn.ba.ddsi.autenticacion.models.entities.usuarios.Rol;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long identificador;

    @Column(name = "nombre", columnDefinition = "VARCHAR(50)", nullable = false)
    private String nombre;

    @Column(name = "apellido", columnDefinition = "VARCHAR(50)", nullable = false)
    private String apellido;

    @Column(name = "fechaNacimiento", nullable = false)
    private LocalDate fechaDeNacimiento;

    @Column(name = "usuario", columnDefinition = "VARCHAR(50)", nullable = false)
    private String usuario;

    @Column(name = "contrasenia", nullable = false)
    private String contrasenia;

    @Column(name = "esAnonimo", nullable = false)
    private Boolean esAnonimo; //TODO: (nicoll) pensar en borrarlo a futuro porque por ser anónimo no necesita registrarse para hacer sus funcionalidades

    @Enumerated(EnumType.STRING)
    private Rol rol;

    @Enumerated(EnumType.STRING)
    @Column(name = "modoNavegacion", nullable = false)
    private ModoNavegacion modoNavegacion; //TODO: (nicoll) el modo de navegación es para todos

    @Column(name = "activo")
    private Boolean activo;


    @ElementCollection
    @CollectionTable(name = "usuario_permisos", joinColumns = @JoinColumn(name = "usuario_id", referencedColumnName = "identificador"))
    @Column(name = "permiso")
    private List<Permiso> permisos;

    public void registrarse(String nombre, String apellido, LocalDate fechaDeNacimiento,
                            String usuario, String contraseniaCifrada, Boolean esAnonimo) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.fechaDeNacimiento = fechaDeNacimiento;
        this.usuario = usuario;
        this.contrasenia = contraseniaCifrada;
        this.esAnonimo = esAnonimo;
        this.activo =  true;
    }

    public Integer edad() {
        LocalDate hoy = LocalDate.now();
        return Period.between(this.fechaDeNacimiento, hoy).getYears();
    }

    public void desactivar() {
        this.activo = false;
    }
}
