package ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos;

import ar.edu.utn.frba.dds.agregador_entities.hechos.Hecho;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ConsensoMultiplesMenciones implements IAlgoritmoDeConsenso {
    @Override
    public TipoDeConsenso tipoDeConsenso() {
        return TipoDeConsenso.MULTIPLESMENCIONES;
    }

    @Override
    public List<Hecho> consensuar (List<Hecho> hechos){
        if (hechos == null || hechos.isEmpty()) return List.of();

        Map<String,List<Hecho>> hechosIguales = hechos.stream().collect(Collectors.groupingBy(this :: claveCanonica));

        List<Hecho> consensuados = new ArrayList<>();

        for (List<Hecho> hechosIgual : hechosIguales.values()) {
            //cantidad de fuentes que tienen hechos con igual contenido
            long fuentesPresentes = hechosIgual.stream().map(Hecho::getNombreFuente).distinct().count();
            if (fuentesPresentes >= 2){
                consensuados.addAll(hechosIgual);
            }
        }

        return consensuados;
    }

}

