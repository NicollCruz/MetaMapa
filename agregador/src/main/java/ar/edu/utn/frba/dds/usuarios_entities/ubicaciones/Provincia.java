package ar.edu.utn.frba.dds.usuarios_entities.ubicaciones;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "provincia")
public class Provincia {
    @Id
    private Long id;

    @Column(name = "nombre", nullable = false)
    private String nombre;
}