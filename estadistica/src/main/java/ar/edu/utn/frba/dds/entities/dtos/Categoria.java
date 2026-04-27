package ar.edu.utn.frba.dds.entities.dtos;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "categoria")
@Data
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false)
    private String nombreCategoria;

    @Column(name = "cantidadHechos", nullable = false)
    private Integer cantidadDeHechos;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "provincia_id")
    private Provincia provinciaConMasHechos;

    @Column(name = "horarioConMasHechos", nullable = false)
    private String horarioConMasHechos;

    public Categoria() {
        // Para JPA
    }

    public Categoria(String nombreCategoria, Provincia provinciaConMasHechos, Integer cantidadDeHechos, String horarioConMasHechos) {
        this.nombreCategoria = nombreCategoria;
        this.cantidadDeHechos = cantidadDeHechos;
        this.horarioConMasHechos = horarioConMasHechos;
        this.provinciaConMasHechos = provinciaConMasHechos;
    }
}
