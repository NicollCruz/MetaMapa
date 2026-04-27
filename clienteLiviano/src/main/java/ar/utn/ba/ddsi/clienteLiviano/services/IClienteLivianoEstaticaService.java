package ar.utn.ba.ddsi.clienteLiviano.services;

import ar.utn.ba.ddsi.clienteLiviano.dto.input.ArchivoCSVInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.output.ArchivoCSVCreacionOutputDTO;

import java.util.List;

public interface IClienteLivianoEstaticaService {
    List<ArchivoCSVInputDTO> obtenerCSV(String token);

    ArchivoCSVInputDTO guardarCSV(ArchivoCSVCreacionOutputDTO archivoCSVCreacionOutputDTO, String token);
}
