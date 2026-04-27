package ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos;

import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import org.springframework.stereotype.Component;

import java.util.List;


// Consenso por defecto, en caso de no especificar ninguno, en este caso todos los hechos se consideran consensuados.
@Component
public class ConsensoPorDefecto implements IAlgoritmoDeConsenso {
    @Override
    public TipoDeConsenso tipoDeConsenso() {
        return TipoDeConsenso.PORDEFECTO;
    }
    @Override
    public List<Hecho> consensuar (List<Hecho> hechos)
    {
        return hechos;
    }
}
