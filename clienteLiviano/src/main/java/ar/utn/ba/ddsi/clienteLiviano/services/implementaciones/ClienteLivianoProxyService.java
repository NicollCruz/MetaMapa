package ar.utn.ba.ddsi.clienteLiviano.services.implementaciones;

import ar.utn.ba.ddsi.clienteLiviano.dto.input.FuenteProxyInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.FuenteUsadaInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.output.ConfigurarFuenteOutputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.output.FuenteCreacionOutputDTO;
import ar.utn.ba.ddsi.clienteLiviano.exceptionHandler.NotFoundException;
import ar.utn.ba.ddsi.clienteLiviano.exceptionHandler.ServiceException;
import ar.utn.ba.ddsi.clienteLiviano.services.IClienteLivianoProxyService;
import ar.utn.ba.ddsi.clienteLiviano.services.internal.WebApiCallerService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;


import java.util.List;

@Service
public class ClienteLivianoProxyService implements IClienteLivianoProxyService {

    private final WebApiCallerService apiCallerService;
    private final String fullUrl;


    public ClienteLivianoProxyService(WebApiCallerService apiCallerService,
                                      @Value("${backend.fuente-proxy.url}") String baseUrl) {
        this.apiCallerService = apiCallerService;
        this.fullUrl = baseUrl + "/fuente-proxy/";
    }


    @Override
    public List<FuenteProxyInputDTO> obtenerFuentes(String token) {
        try {
            return apiCallerService.getList(fullUrl +"/fuentes" , FuenteProxyInputDTO.class);
        } catch (WebClientResponseException e ) {
            throw new ServiceException("Error del servidor: " + e.getStatusCode());
        } catch (Exception e) {
            throw new ServiceException("Ha ocurrido un error al cargar las fuentes de proxy" + e.getMessage());
        }
    }

    public FuenteUsadaInputDTO obtenerFuenteUsada(String token) {
        try {
            return apiCallerService.get(fullUrl + "/configuracion", FuenteUsadaInputDTO.class);
        } catch (NotFoundException e ) {
                return null;
        } catch (Exception e) {
            throw new ServiceException("Ha ocurrido un error al cargar la fuente usada de proxy" + e.getMessage());
        }
    }

    public Long agregarFuente(FuenteCreacionOutputDTO fuenteCreacionOutputDTO, String token) {
        try {

            JsonNode response = apiCallerService.post(fullUrl +"/fuentes",fuenteCreacionOutputDTO, JsonNode.class);

            if (response != null && response.has("data")) {
                return response.get("data").asLong();
            }

            throw new ServiceException("La respuesta del servidor no trajo el ID en el campo 'data'");
        } catch (WebClientResponseException e ) {
            throw new ServiceException("Error del servidor: " + e.getStatusCode());
        } catch (Exception e) {
            throw new ServiceException("Ha ocurrido un error al intentar cargar la nueva fuente de proxy" + e.getMessage());
        }
    }

    public String configurarFuente(ConfigurarFuenteOutputDTO configurarFuenteOutputDTO, String token) {
        try {

            JsonNode response = apiCallerService.post(fullUrl + "/configuracion",configurarFuenteOutputDTO, JsonNode.class);

            if (response != null && response.has("data")) {
                return response.get("data").asText();
            }

            throw new ServiceException("La respuesta del servidor no la cadena de caracteres en el campo 'data'");
        } catch (WebClientResponseException e ) {
            throw new ServiceException("Error del servidor: " + e.getStatusCode());
        } catch (Exception e) {
            throw new ServiceException("Ha ocurrido un error al configurar una fuente" + e.getMessage());
        }
    }


}
