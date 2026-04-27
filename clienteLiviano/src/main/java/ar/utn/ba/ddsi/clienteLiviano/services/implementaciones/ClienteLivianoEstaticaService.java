package ar.utn.ba.ddsi.clienteLiviano.services.implementaciones;

import ar.utn.ba.ddsi.clienteLiviano.dto.input.ArchivoCSVInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.output.ArchivoCSVCreacionOutputDTO;
import ar.utn.ba.ddsi.clienteLiviano.exceptionHandler.ServiceException;
import ar.utn.ba.ddsi.clienteLiviano.services.IClienteLivianoEstaticaService;
import ar.utn.ba.ddsi.clienteLiviano.services.internal.WebApiCallerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

@Service
public class ClienteLivianoEstaticaService implements IClienteLivianoEstaticaService {

    private final WebApiCallerService apiCallerService;
    private final String baseUrl;
    private final String fullUrl;

    public ClienteLivianoEstaticaService(WebApiCallerService apiCallerService,
                                         @Value("${backend.fuente-estatica.url}") String baseUrl) {
        this.apiCallerService = apiCallerService;
        this.baseUrl = baseUrl;
        this.fullUrl = baseUrl + "/fuente-estatica/csv";
    }

    @Override
    public List<ArchivoCSVInputDTO> obtenerCSV(String token) {
        try {

            return apiCallerService.getList(fullUrl, ArchivoCSVInputDTO.class);
        } catch (WebClientResponseException e) {
            throw new ServiceException("Error del servidor: " + e.getStatusCode());
        } catch (Exception e) {
            throw new ServiceException("Error al obtener los csv cargados: " + e.getMessage());
        }
    }

    @Override
    public ArchivoCSVInputDTO guardarCSV(ArchivoCSVCreacionOutputDTO archivoCSVCreacionOutputDTO,
                                         String token) {
        try {
            String fullUrl = baseUrl + "/fuente-estatica/csv";
            return apiCallerService.post(fullUrl, archivoCSVCreacionOutputDTO, ArchivoCSVInputDTO.class);
        } catch (Exception e) {
            System.out.println("EXPLOTÓ EL CLIENTE: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}
