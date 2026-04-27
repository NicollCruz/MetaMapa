package ar.edu.utn.frba.dds.usuarios_entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "categoria")
@Data
public class Categoria
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long identificador;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    public Categoria(String nombre) {
        this.nombre = nombre;
    }
}
