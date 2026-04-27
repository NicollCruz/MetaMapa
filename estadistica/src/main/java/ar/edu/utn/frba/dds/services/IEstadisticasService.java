package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.entities.dtos.output.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.entities.dtos.output.HorarioOutputDTO;
import ar.edu.utn.frba.dds.entities.dtos.output.ProvinciaOutputDTO;

public interface IEstadisticasService {

    String obtenerCategoriaConMasHechos();

    long obtenerCantidadDeApariciones();

    String diaConMasHechos(long categoriaId);

    long cantidadHechosEnEseDia(long categoriaId);

    long cantidadDeSolicitudesSpam();

    byte[] obtenerCSVDeColecciones();

    byte[] obtenerCSVDeCategorias();
}
