package ar.edu.utn.frba.dds.agregador_entities.hechos;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "ContenidoMultimedia")
public class ContenidoMultimedia
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long identificador;

    @Column(name = "tipo", nullable = true)
    private String tipo; // creo que a futuro nunca lo usaremos, pero anyways ajaja

    @Column(name = "contenido", nullable = true)
    private String contenido;

    public ContenidoMultimedia(String tipo, String contenido) {
        this.tipo = tipo;
        this.contenido = contenido;
    }
}
