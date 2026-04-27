package ar.edu.utn.frba.dds.usuarios_entities.Ubicaciones;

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
@Table(name = "ciudad")
public class Ciudad {
    @Id
    private Long id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "latitud", nullable = false)
    private Double latitud;

    @Column(name = "longitud", nullable = false)
    private Double longitud;

    @ManyToOne(optional = false)
    @JoinColumn(name = "provinciaId")
    private Provincia provincia;
}