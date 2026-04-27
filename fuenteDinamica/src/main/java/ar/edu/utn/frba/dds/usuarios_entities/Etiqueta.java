package ar.edu.utn.frba.dds.usuarios_entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Etiqueta")
public class Etiqueta
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long identificador;

    @Column(name = "nombreEtiqueta")
    private String nombreEtiqueta;
}
