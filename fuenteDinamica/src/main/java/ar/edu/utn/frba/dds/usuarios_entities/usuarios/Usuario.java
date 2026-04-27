package ar.edu.utn.frba.dds.usuarios_entities.usuarios;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Usuario")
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
    private Boolean esAnonimo;

    @Enumerated(EnumType.STRING)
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

    public void registrarse(String nombre, String apellido, LocalDate fechaDeNacimiento, Boolean esAnonimo) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.fechaDeNacimiento = fechaDeNacimiento;
        this.esAnonimo = esAnonimo;
        this.rol = Rol.CONTRIBUYENTE; // Al registrarse tendremos un contribuyente
    }

    public Integer edad() {
        LocalDate hoy = LocalDate.now();
        return Period.between(this.fechaDeNacimiento, hoy).getYears();
    }

    public Boolean esAdministrador() {
        return Rol.ADMINISTRADOR.equals(this.rol);
    }

    public Boolean esContribuyente() {
        return Rol.CONTRIBUYENTE.equals(this.rol);
    }

    public Boolean esVisualizador() { return Rol.VISUALIZADOR.equals(this.rol); }

    /*
    public void etiquetarHecho(Etiqueta etiqueta, Hecho hecho) {
        hecho.agregarEtiqueta(etiqueta);
    }
    */
    
    public void definirModoNavegacion(ModoNavegacion modoNavegacion) {
        this.modoNavegacion = modoNavegacion;
    }
}
