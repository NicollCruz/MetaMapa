package ar.edu.utn.frba.dds.usuarios_entities.usuarios;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Entity
@Table(name = "usuario")
@Data
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //delega la responsabilidad a la base de datos
    private Long identificador;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "apellido", nullable = false)
    private String apellido;

    @Column(name = "fechaNacimiento", nullable = false)
    private LocalDate fechaDeNacimiento;

    @Column(name = "usuario", columnDefinition = "VARCHAR(50)", nullable = false)
    private String usuario;

    @Column(name = "contrasenia", nullable = false)
    private String contrasenia;

    @Column(name = "esAnonimo", nullable = false)
    private Boolean esAnonimo;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false)
    private Rol rol;

    @Enumerated(EnumType.STRING)
    @Column(name = "modoNavegacion", nullable = false)
    private ModoNavegacion modoNavegacion;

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

    public Boolean esAdministrador() {
        return Rol.ADMINISTRADOR.equals(this.rol);
    }

    public Boolean esContribuyente() {
        return Rol.CONTRIBUYENTE.equals(this.rol);
    }

    public Boolean esVisualizador() {
        return Rol.VISUALIZADOR.equals(this.rol);
    }

}
