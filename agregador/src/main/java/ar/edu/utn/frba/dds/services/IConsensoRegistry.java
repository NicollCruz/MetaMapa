package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos.IAlgoritmoDeConsenso;
import ar.edu.utn.frba.dds.agregador_entities.colecciones.consensos.TipoDeConsenso;

import java.util.List;
import java.util.Map;

public interface IConsensoRegistry {
    IAlgoritmoDeConsenso obtenerAlgoritmoDeConsenso(TipoDeConsenso tipoDeConsenso);
    List<TipoDeConsenso> tiposDisponibles();
    Map<TipoDeConsenso, IAlgoritmoDeConsenso> obtenerTodos();
}
