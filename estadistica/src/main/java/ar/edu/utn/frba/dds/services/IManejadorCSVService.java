package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.entities.dtos.output.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.entities.dtos.output.ColeccionOutputDTO;

import java.util.List;

public interface IManejadorCSVService {

    byte[] exportarColeccionesACsv(List<ColeccionOutputDTO> colecciones);

    byte[] exportarCategoriasACsv(List<CategoriaOutputDTO> categorias);
}
