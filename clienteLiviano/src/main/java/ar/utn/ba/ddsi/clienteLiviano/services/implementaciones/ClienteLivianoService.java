package ar.utn.ba.ddsi.clienteLiviano.services.implementaciones;

import ar.utn.ba.ddsi.clienteLiviano.dto.input.*;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.georef.CiudadInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.georef.ProvinciaInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.output.*;
import ar.utn.ba.ddsi.clienteLiviano.exceptionHandler.NotFoundException;
import ar.utn.ba.ddsi.clienteLiviano.exceptionHandler.ServiceException;
import ar.utn.ba.ddsi.clienteLiviano.exceptionHandler.SpamValidationException;
import ar.utn.ba.ddsi.clienteLiviano.services.IClienteLivianoDinamicaService;
import ar.utn.ba.ddsi.clienteLiviano.services.IClienteLivianoService;
import ar.utn.ba.ddsi.clienteLiviano.services.internal.WebApiCallerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class ClienteLivianoService implements IClienteLivianoService {

    // NOTE: Esto queda tal cual
    private final IClienteLivianoDinamicaService clienteLivianoDinamicaService;

    private final WebApiCallerService apiCallerService;
    private final String urlPublica;
    private final String urlAdministrativa;

    public ClienteLivianoService(WebApiCallerService apiCallerService,
                                 @Value("${backend.agregador.url}") String clienteUrl,
                                 ClienteLivianoDinamicaService clienteLivianoDinamicaService) {
        this.apiCallerService = apiCallerService;
        this.urlPublica = clienteUrl + "api/publico";
        this.urlAdministrativa = clienteUrl + "api/administrativo";


        this.clienteLivianoDinamicaService= clienteLivianoDinamicaService;
    }

    @Override
    public PageResponseInputDTO<ColeccionDataInputDTO> obtenerColecciones(int page, int size) {
        try {
            String url = urlPublica +"/colecciones?page=" + page + "&size=" + size;

            ParameterizedTypeReference<PageResponseInputDTO<ColeccionDataInputDTO>> typeRef = new ParameterizedTypeReference<>() {};

            return apiCallerService.getPublic(url, typeRef);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            throw new ServiceException("Error al obtener colecciones: " + e.getMessage());
        }
    }

    @Override
    public List<FuenteInputDTO> obtenerFuentesDisponibles (){
        try{
            String url = urlAdministrativa +"/fuentes";
            return apiCallerService.getList(url,FuenteInputDTO.class);
        } catch (Exception e){
            throw new ServiceException("Error al obtener fuentes disponibles: " + e.getMessage());
        }

    }

    @Override
    public PageResponseInputDTO<ColeccionDTO> obtenerColeccionesDatos(int page, int size) {
        try {
            String url = urlAdministrativa +"/colecciones/data?page=" + page + "&size=" + size;

            ParameterizedTypeReference<PageResponseInputDTO<ColeccionDTO>> typeRef = new ParameterizedTypeReference<>() {};

            return apiCallerService.get(url, typeRef);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            throw new ServiceException("Error al obtener colecciones: " + e.getMessage());
        }
    }

    @Override
    public List<HechoInputDTO> obtenerTodosLosHechos(String coleccion_handle) {
        try {
            String url = urlPublica + "/colecciones/{coleccion_handle}/hechos";
            return apiCallerService.getListPublic(url, HechoInputDTO.class, coleccion_handle);
        } catch (WebClientResponseException.NotFound e) {
            throw new ServiceException("No se encontraron hechos para la colección: " + coleccion_handle);
        } catch (WebClientResponseException e) {
            throw new ServiceException("Error del servidor al obtener hechos: " + e.getStatusCode());
        } catch (Exception e) {
            throw new ServiceException("Error al obtener hechos: " + e.getMessage());
        }
    }

    @Override
    public ColeccionDataInputDTO obtenerColeccion(String coleccionHandle) {
        try {
            String url = urlPublica + "/colecciones/{coleccion_handle}";
            return apiCallerService.getPublic(url, ColeccionDataInputDTO.class, coleccionHandle);
        } catch (WebClientResponseException.NotFound e) {
            throw new NotFoundException("Colección con handle '" + coleccionHandle + "' no encontrada");
        } catch (WebClientResponseException e) {
            throw new ServiceException("Error del servidor: " + e.getStatusCode());
        } catch (Exception e) {
            throw new ServiceException("Error al obtener colección: " + e.getMessage());
        }
    }

    public PageResponseInputDTO<HechoInputDTO> obtenerHechosAsociados(String handle, int page, int size) {
        try {

            String url = urlPublica + "/colecciones/{coleccion_handle}/hechos-asociados?page=" + page + "&size=" + size;

            ParameterizedTypeReference<PageResponseInputDTO<HechoInputDTO>> typeRef = new ParameterizedTypeReference<>() {};

            return apiCallerService.getPublic(url, typeRef, handle);
        } catch (WebClientResponseException.NotFound e) {
        throw new NotFoundException("Colección con handle '" + handle + "' no encontrada");
        } catch (WebClientResponseException e) {
            throw new ServiceException("Error del servidor: " + e.getStatusCode());
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener hechos asociados: " + e.getMessage());
        }
    }

    public List<Integer> obtenerSolicitudesDeCliente(long id){
        try{
            String url = urlPublica + "/solicitudes/" + id;

            RestTemplate restTemplate = new RestTemplate();

            // Usar ParameterizedTypeReference para manejar List<List<Object>>
            ResponseEntity<List<List<Object>>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<List<Object>>>() {}
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                List<List<Object>> body = response.getBody();

                if (!body.isEmpty() && !body.get(0).isEmpty()) {
                    List<Object> innerList = body.get(0);
                    List<Integer> conteos = new ArrayList<>();

                    for (Object obj : innerList) {
                        conteos.add(((Number) obj).intValue());
                    }

                    return conteos; // [0, 2, 2]
                }
            }

            return Arrays.asList(0, 0, 0);
        }
        catch (Exception e){
            throw new ServiceException("Error al obtener solicitudes de cliente: " + e.getMessage());
        }
    }

    public PageResponseInputDTO<HechoInputDTO> obtenerHechosConsensuados(String handle, int page, int size) {
        try {
            String url = urlPublica + "/colecciones/{coleccion_handle}/hechos-consensuados?page=" + page + "&size=" + size;

            ParameterizedTypeReference<PageResponseInputDTO<HechoInputDTO>> typeRef = new ParameterizedTypeReference<>() {};

            return apiCallerService.getPublic(url, typeRef, handle);
        } catch (WebClientResponseException.NotFound e) {
            throw new NotFoundException("Colección con handle '" + handle + "' no encontrada");
        } catch (WebClientResponseException e) {
            throw new ServiceException("Error del servidor: " + e.getStatusCode());
        } catch (Exception e) {
            throw new ServiceException("Error al obtener hechos Consensuados: " + e.getMessage());
        }
    }

    @Override
    public PageResponseInputDTO<HechoInputDTO> obtenerTodosLosHechos(int page, int size) {
        try {
            String url = String.format("%s/hechos?page=%d&size=%d", urlPublica, page, size);

            ParameterizedTypeReference<PageResponseInputDTO<HechoInputDTO>> typeRef = new ParameterizedTypeReference<>() {};

            return apiCallerService.getPublic(url, typeRef);
        } catch (WebClientResponseException.NotFound e) {
            throw new NotFoundException("Hechos no encontrados");
        } catch (WebClientResponseException e) {
            throw new ServiceException("Error del servidor: " + e.getStatusCode());
        } catch (Exception e) {
            throw new ServiceException("Error al obtener hechos: " + e.getMessage());
        }
    }

    @Override
    public List<CategoriaInputDTO> obtenerCategorias() {
        try {
            String url = urlPublica + "/categorias";
            return apiCallerService.getListPublic(url, CategoriaInputDTO.class);

        } catch (WebClientResponseException.NotFound e) {
            throw new NotFoundException("No se han encontrado las categorias");
        } catch (WebClientResponseException e) {
            throw new ServiceException("Error del servidor: " + e.getStatusCode());
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener categorias: " + e.getMessage());
        }
    }

    @Override
    public List<ProvinciaInputDTO> obtenerProvincias() {
        try {
            String url = urlPublica +  "/provincias";
            return apiCallerService.getListPublic(url, ProvinciaInputDTO.class);
        } catch (NotFoundException e) {
            throw new NotFoundException("No se han encontrado las provincias");
        } catch (WebClientResponseException e) {
            throw new ServiceException("Error del servidor: " + e.getStatusCode());
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener las provincias: " + e.getMessage());
        }
    }

    @Override
    public List<CiudadInputDTO> obtenerCiudades(Long id) {
        try {
            String url = urlPublica + "/provincias/{id}/ciudades";

            return apiCallerService.getListPublic(url, CiudadInputDTO.class, id);
        } catch (WebClientResponseException.NotFound e) {
            throw new NotFoundException("No se han encontrado las ciudades");
        } catch (WebClientResponseException e) {
            throw new ServiceException("Error del servidor: " + e.getStatusCode());
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener las ciudades: " + e.getMessage());
        }
    }

    @Override
    public MetricasInputDTO obtenerMetricas(){
        try {
            String url = urlPublica + "/metricas";
            return apiCallerService.get(url, MetricasInputDTO.class);
        } catch (NotFoundException e) {
            throw new NotFoundException("No se han encontrado las métricas");
        } catch (WebClientResponseException e) {
            throw new ServiceException("Error del servidor: " + e.getStatusCode());
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener las métricas: " + e.getMessage());
        }
    }


    @Override
    public List<HechoInputDTO> obtenerHechosFiltrados(String coleccion_handle, List<CriterioInputDTO> filtros) {
        try {
            String url = urlPublica + "/colecciones/" + coleccion_handle + "/hechos";

            // Usar array en lugar de List - esto es compatible con Class<T>
            HechoInputDTO[] resultadoArray = apiCallerService.postPublic(url, filtros, HechoInputDTO[].class);

            System.out.println("🔥 ENTRO AL SERVICE 🔥");
            System.out.println("Handle: " + coleccion_handle);
            System.out.println("filtros: " + filtros);
            System.out.println("formato: " + resultadoArray);
            // Convertir array a lista
            return resultadoArray != null ? Arrays.asList(resultadoArray) : List.of();

        } catch (NotFoundException e) {
            throw new NotFoundException("No se han encontrado hechos para la colección: " + coleccion_handle);
        } catch (WebClientResponseException e) {
            throw new ServiceException("Error del servidor: " + e.getStatusCode());
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener los hechos filtrados: " + e.getMessage());
        }
    }


    @Override
    public HechoInputDTO obtenerHecho(Long id) {
        try {
            String url = urlPublica + "/hechos/{id}";
            return apiCallerService.getPublic(url, HechoInputDTO.class, id);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener el hecho: " + e.getMessage());
        }
    }

    @Override
    public PageResponseInputDTO<HechoInputDTO> mostrarHechosDeUsuario(Long idUsuario, int page, int size, String token) {
        try {
            PageResponseInputDTO<HechoInputDTO> responseDinamica = clienteLivianoDinamicaService.mostrarHechosDeUsuario(idUsuario, page, size, token);

            List<HechoInputDTO> hechos = new ArrayList<>();

            hechos.addAll(responseDinamica.getHechos());
            hechos.forEach(this::calcularEditables);

            return new PageResponseInputDTO(
                page,
                size,
                responseDinamica.getTotalElements(),
                responseDinamica.getTotalPages(),
                hechos
        );
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener hechos del usuario: " + e.getMessage());
        }
    }

    @Override
    public PageResponseInputDTO<HechoInputDTO>  obtenerHechoConOrigen(Long idOrigen, String fuenteOrigen){
        try {
            String url = urlPublica + "/hechos?idOrigen={idOrigen}&fuenteOrigen={fuenteOrigen}";

            ParameterizedTypeReference<PageResponseInputDTO<HechoInputDTO>> typeRef = new ParameterizedTypeReference<>() {};

            return apiCallerService.getPublic(url, typeRef, idOrigen, fuenteOrigen);
        } catch (Exception e) {
            throw new ServiceException("Error al obtener hechos dinámicos del usuario: " + e.getMessage());
        }
    }

    public void calcularEditables(HechoInputDTO hecho){
        if(hecho.getFechaModificacion() != null){
            long dias = ChronoUnit.DAYS.between(hecho.getFechaModificacion(), LocalDate.now());
            hecho.setEditable(dias < 7 );
            hecho.setDiasRestantesEdicion(dias < 7 ?7 - (int)dias :0);
        }else{
            hecho.setEditable(false);
            hecho.setDiasRestantesEdicion(0);
        }
    }

    @Override
    public void metodoDePrueba(){
        //throw new ServiceException("Metodo de prueba");
    }
    
    @Override
    public SolicitudInputDTO crearSolicitud(CrearSolicitudOutputDTO formularioDto) {
        try {
            String url = urlPublica + "/solicitud";
            return apiCallerService.postPublic(url, formularioDto, SolicitudInputDTO.class);
        } catch (WebClientResponseException.BadRequest e) {
            Map<String, Object> errorBody = e.getResponseBodyAs(new ParameterizedTypeReference<>() {
            });
            if (errorBody != null && "SPAM_DETECTADO".equals(errorBody.get("codigo"))) {
                System.out.println("Error de spam detectado: " + errorBody.get("errores"));
                throw new SpamValidationException((String) errorBody.get("errores"));
            }
            throw e;
        }
    }

    @Override
    public List<SolicitudInputDTO> mostrarSolicitudes ( String token){
        try {
            String url =  urlAdministrativa + "/solicitudes";
            return apiCallerService.getList(url, SolicitudInputDTO.class);
        } catch (WebClientResponseException.BadRequest e) {
            Map<String, Object> errorBody = e.getResponseBodyAs(new ParameterizedTypeReference<>() {
            });
            String codigoError = (String) (errorBody != null ? errorBody.get("codigo") : null);
            if (errorBody != null && "".equals(codigoError)){
                System.out.println("Error de solicitudes: " + errorBody.get("errores"));
                throw new SpamValidationException((String) errorBody.get("errores"));
            }
            throw e;
        }
    }

    @Override
    public Boolean aceptarCambioSolicitud(Long id, ActualizarEstadoSolicitudOutputDTO actualEstadoSolicitudOutputDTO, String token){
        try {
            System.out.println("EN SERVIDOR:" + actualEstadoSolicitudOutputDTO);
            String url = urlAdministrativa + "/solicitud/{idSolicitud}";
            return apiCallerService.patch(url, actualEstadoSolicitudOutputDTO, Boolean.class, id);

        }catch (WebClientResponseException.BadRequest e) {
            Map<String, Object> errorBody = e.getResponseBodyAs(new ParameterizedTypeReference<>() {
            });
            String codigoError = (String) (errorBody != null ? errorBody.get("codigo") : null);
            if (errorBody != null && "".equals(codigoError)){
                System.out.println("Error de Cambio de estado Solicitud: " + errorBody.get("errores"));
                throw new SpamValidationException((String) errorBody.get("errores"));
            }
            throw e;
        }
    }

    @Override
    public ColeccionDTO crearColeccion (ColeccionInputDTO dto, String token){
        /*
        System.out.println("➡Enviando a agregador:");
        System.out.println("DTO recibido: " + dto);
         */
        System.out.println("--------------------------------------------");
        System.out.println("➡ Enviando a agregador: " + dto);
        System.out.println("Titulo: " + dto.getTitulo());
        System.out.println("Descripcion: " + dto.getDescripcion());
        System.out.println("IdAdmin: " + dto.getIdAdmin());
        System.out.println("Criterios: " + dto.getCriterios());
        System.out.println("Fuente: " + dto.getFuenteNueva());
        System.out.println("Consenso: " + dto.getAlgoritmoDeConsenso());


        if (dto.getCriterios() != null) {
            dto.getCriterios().forEach(c -> {
                System.out.println("Tipo: " + c.getTipo());
                System.out.println("Valor: " + c.getValor());
                System.out.println("ValorSecundario: " + c.getValorSecundario());
            });
        }
        System.out.println("Token: " + token);
        try {
            String url = urlAdministrativa + "/colecciones";
            return apiCallerService.post(url, dto, ColeccionDTO.class);
            /*
            return webClientAdministrativo.post().uri("/colecciones")
                    .bodyValue(dto)
                    .header("Authorization", token)
                    .retrieve().bodyToMono(ColeccionDTO.class).block();

             */
        } catch (Exception e) {
            throw new ServiceException("Error al crear coleccion: "
                    + e.getMessage());
        }

    }

    @Override
    public ColeccionDTO editarColeccion (String handle, ColeccionInputDTO dto, String token){

        System.out.println("--------------EDICION------------------------------");
        System.out.println("➡ Enviando a agregador: " + dto);
        System.out.println("Titulo: " + dto.getTitulo());
        System.out.println("Descripcion: " + dto.getDescripcion());
        System.out.println("IdAdmin: " + dto.getIdAdmin());
        System.out.println("Criterios: " + dto.getCriterios());
        System.out.println("Fuente: " + dto.getFuenteNueva());
        System.out.println("Consenso: " + dto.getAlgoritmoDeConsenso());


        try {
            String url = urlAdministrativa + "/colecciones/{handle}";
            return apiCallerService.put(url, dto, ColeccionDTO.class, handle);
            /*
            return webClientAdministrativo.put().uri("/colecciones/{handle}", handle)
                    .bodyValue(dto)
                    .header("Authorization", token)
                    .retrieve().bodyToMono(ColeccionDTO.class).block();

             */
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException("Error al editar coleccion: " + e.getMessage());
        }
    }



    @Override
    public List<NombreCriterioDTO> obtenerCriterios(){
        try {
            String url = urlPublica + "/criterios";
            return apiCallerService.getListPublic(url,NombreCriterioDTO.class);
            
        } catch (Exception e) {
            throw new ServiceException("Error al obtener criterios: " + e.getMessage());
        }
    }

    @Override
    public CategoriaInputDTO crearCategoria(CategoriaOutputDTO categoriaNueva, String token){
        try {
            String url = urlAdministrativa + "/categorias";
            return apiCallerService.post(url, categoriaNueva,CategoriaInputDTO.class);

        } catch (Exception e) {
            throw new ServiceException("Error al crear categoria: " + e.getMessage());
        }
    }

    @Override
    public void eliminarColeccion(String handle) {
        try {
            String url = urlAdministrativa + "/colecciones/{handle}";

            apiCallerService.delete(url, handle);
        } catch (Exception e) {
            throw new ServiceException("Error al intentar eliminar la colección " + e.getMessage());
        }
    }

    /*
    @Override
    public void agregarCriterio(String handle, CriterioInputDTO criterio) {
        webClientAdministrativo.patch()
                .uri("/colecciones/{handle}/criterio", handle)
                .bodyValue(criterio)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
*/

}
