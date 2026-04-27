package ar.edu.utn.frba.dds.models.entities.fuentesURL;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "fuentesAsociadas")
public class Fuente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //delega la responsabilidad a la base de datos
    private Long id;

    @Column(name = "nombre", nullable = false)
    private String nombreClave;

    @Column(name = "url")
    private String url;

    @Column(name = "tipoFuente")
    private String tipoFuente;//si es proxy (páginas org) o MetaMapa
}
