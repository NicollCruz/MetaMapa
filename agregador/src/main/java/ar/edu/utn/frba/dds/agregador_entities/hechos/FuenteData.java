package ar.edu.utn.frba.dds.agregador_entities.hechos;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "fuenteData")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FuenteData {
    @Id // 3. Define la clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "fuenteOrigen")
    private Fuente fuenteOrigen;

    @Column(name = "nombreFuente")
    private String nombreFuente;
}
