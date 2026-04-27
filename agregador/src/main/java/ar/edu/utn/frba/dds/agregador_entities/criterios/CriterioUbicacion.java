package ar.edu.utn.frba.dds.agregador_entities.criterios;


import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "CriterioUbicacion")
public class CriterioUbicacion extends Criterio {

    @Column(name = "latitud")
    private String latitud;
    @Column(name = "longitud")
    private String longitud;

    public static boolean doubleLike(double a, double b, double epsilon) {
        return Math.abs(a - b) < epsilon;
    }

    public Boolean aplicarCriterio(Hecho hecho){
        return (doubleLike(hecho.getLongitud(), Double.parseDouble(longitud), 5.0)
                && doubleLike(hecho.getLatitud(), Double.parseDouble(latitud), 5.0));
    }

}
