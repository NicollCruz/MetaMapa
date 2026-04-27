package ar.edu.utn.frba.dds.services;


import ar.edu.utn.frba.dds.models.dtos.input.ArchivoCSVInputDTO;
import ar.edu.utn.frba.dds.models.dtos.input.HechoFuenteInputDTO;
import ar.edu.utn.frba.dds.models.dtos.output.ArchivoCSVOutputDTO;
import ar.edu.utn.frba.dds.models.entities.ArchivoCSV;
import java.util.List;

public interface IFuenteEstaticaService {
    List<HechoFuenteInputDTO> obtenerTodosLosHechos();
    List<HechoFuenteInputDTO> obtenerHechosPorCSV(Long identificadorCSV);
    List<ArchivoCSVOutputDTO> obtenerArchivosCSV();
    ArchivoCSVOutputDTO obtenerArchivoCSV(Long identificadorCSV);
    ArchivoCSVOutputDTO agregarArchivoCSV(ArchivoCSVInputDTO nuevoCSV);
    void eliminarArchivoCSV(Long identificadorArchivoCSV);
}

