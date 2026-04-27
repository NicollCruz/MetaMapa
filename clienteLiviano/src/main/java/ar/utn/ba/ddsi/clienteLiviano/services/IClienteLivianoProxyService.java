package ar.utn.ba.ddsi.clienteLiviano.services;

import ar.utn.ba.ddsi.clienteLiviano.dto.input.FuenteProxyInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.FuenteUsadaInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.output.ConfigurarFuenteOutputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.output.FuenteCreacionOutputDTO;

import java.util.List;

public interface IClienteLivianoProxyService {
    List<FuenteProxyInputDTO> obtenerFuentes(String token);

    FuenteUsadaInputDTO obtenerFuenteUsada(String token);

    Long agregarFuente(FuenteCreacionOutputDTO fuenteCreacionOutputDTO, String token);

    String configurarFuente(ConfigurarFuenteOutputDTO configurarFuenteOutputDTO, String token);
}
