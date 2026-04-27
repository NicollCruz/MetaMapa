package ar.edu.utn.frba.dds.repositories;

import ar.edu.utn.frba.dds.entities.dtos.output.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.entities.dtos.output.ColeccionOutputDTO;

import java.util.List;

public interface IEstadisticasRepository {

    public List<ColeccionOutputDTO> obtenerColecciones();

    public List<CategoriaOutputDTO> obtenerCategorias();
}
