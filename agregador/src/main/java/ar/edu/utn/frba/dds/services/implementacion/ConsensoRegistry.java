package ar.edu.utn.frba.dds.services.implementacion;

import ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos.IAlgoritmoDeConsenso;
import ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos.TipoDeConsenso;
import ar.edu.utn.frba.dds.services.IConsensoRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ConsensoRegistry implements IConsensoRegistry {
    private final Map<TipoDeConsenso, IAlgoritmoDeConsenso> estrategias;

    @Autowired
    public ConsensoRegistry(List<IAlgoritmoDeConsenso> estrategiasList) {
        this.estrategias = estrategiasList.stream()
                .collect(Collectors.toMap(IAlgoritmoDeConsenso::tipoDeConsenso, e -> e));
    }

    @Override
    public IAlgoritmoDeConsenso obtenerAlgoritmoDeConsenso(TipoDeConsenso tipo) {
        IAlgoritmoDeConsenso algoritmo = estrategias.get(tipo);
        if (algoritmo == null) {
            throw new IllegalArgumentException("No existe un algoritmo registrado para: " + tipo);
        }
        return algoritmo;
    }

    @Override
    public List<TipoDeConsenso> tiposDisponibles() {
        return new ArrayList<>(estrategias.keySet());
    }

    @Override
    public Map<TipoDeConsenso, IAlgoritmoDeConsenso> obtenerTodos() {
        System.out.println("Obtener todos los consensos de services ");
        return Collections.unmodifiableMap(estrategias);
    }
}
