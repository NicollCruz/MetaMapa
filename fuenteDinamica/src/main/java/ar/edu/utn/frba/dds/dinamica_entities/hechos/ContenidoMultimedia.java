package ar.edu.utn.frba.dds.dinamica_entities.hechos;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "ContenidoMultimedia")
public class ContenidoMultimedia
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long identificador;

    @Column(name = "tipo", nullable = false)
    private String tipo; // creo que a futuro nunca lo usaremos, pero anyways ajaja

    @Column(name = "contenido", nullable = false)
    private String contenido;

    public ContenidoMultimedia(String tipo, String contenido) {
        this.tipo = tipo;
        this.contenido = contenido;
    }

}
