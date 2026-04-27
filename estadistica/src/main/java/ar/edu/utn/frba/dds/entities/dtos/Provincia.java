package ar.edu.utn.frba.dds.entities.dtos;


import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "provincia")
@Data
public class Provincia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre")
    private String nombreProvincia;

    @Column(name = "cantidadHechos")
    private Integer cantidadDeHechos;

    public Provincia(){}

    public Provincia(String nombreProvincia, Integer cantidadDeHechos) {
        this.nombreProvincia = nombreProvincia;
        this.cantidadDeHechos = cantidadDeHechos;
    }
}
