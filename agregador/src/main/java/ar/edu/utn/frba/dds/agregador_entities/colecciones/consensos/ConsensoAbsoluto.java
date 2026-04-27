package ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos;

import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ConsensoAbsoluto implements IAlgoritmoDeConsenso {
    @Override
    public TipoDeConsenso tipoDeConsenso() {
        return TipoDeConsenso.ABSOLUTO;
    }

    public List<Hecho> consensuar(List<Hecho> hechos) {
        if (hechos == null || hechos.isEmpty()) {
            return List.of();
        }

        long totalFuentes = hechos.stream()
                .map(Hecho::getNombreFuente)
                .distinct()
                .count();


        Map<String, List<Hecho>> agrupados = hechos.stream()
                .collect(Collectors.groupingBy(this::claveCanonica));


        List<Hecho> consensuados = new ArrayList<>();

        // El for se mantiene limpio como pediste
        for (List<Hecho> grupo : agrupados.values()) {
            long fuentes = grupo.stream().map(Hecho::getNombreFuente).distinct().count();
            if (fuentes == totalFuentes) {
                consensuados.addAll(grupo);;
            }
        }

        return consensuados;
    }

}
