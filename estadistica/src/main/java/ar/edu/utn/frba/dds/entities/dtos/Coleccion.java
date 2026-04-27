package ar.edu.utn.frba.dds.entities.dtos;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "coleccion")
@Data
public class Coleccion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "provincia_id")
    private Provincia provinciaConMasHechos;

    public Coleccion() {}

    public Coleccion(String nombre, Provincia provinciaConMasHechos) {
        this.nombre = nombre;
        this.provinciaConMasHechos = provinciaConMasHechos;
    }
}
