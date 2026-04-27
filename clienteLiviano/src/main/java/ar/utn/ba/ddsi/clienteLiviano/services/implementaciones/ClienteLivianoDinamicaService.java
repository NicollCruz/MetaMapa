package ar.utn.ba.ddsi.clienteLiviano.services.implementaciones;

import ar.utn.ba.ddsi.clienteLiviano.dto.FormularioCreacionDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.*;
import ar.utn.ba.ddsi.clienteLiviano.dto.output.DevolucionModificacionInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.output.HechoCreacionOutputDTO;
import ar.utn.ba.ddsi.clienteLiviano.exceptionHandler.ServiceException;
import ar.utn.ba.ddsi.clienteLiviano.services.IClienteLivianoDinamicaService;
import ar.utn.ba.ddsi.clienteLiviano.services.internal.WebApiCallerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

@Service
public class ClienteLivianoDinamicaService implements IClienteLivianoDinamicaService {
    private final WebApiCallerService apiCallerService;
    private final String baseUrl;

    public ClienteLivianoDinamicaService(WebApiCallerService apiCallerService,
                                        @Value("${backend.fuente-dinamica.url}") String baseUrl) {
        this.apiCallerService = apiCallerService;
        this.baseUrl = baseUrl;
    }

    @Override
    public void crearHecho(FormularioCreacionDTO formulario) {
        HechoCreacionOutputDTO dto = this.instanciarHechoCreacionDesdeFormulario(formulario);
        try {
            String fullUrl = baseUrl + "/hechos";
            apiCallerService.postPublic(fullUrl, dto, Void.class);
        } catch (Exception e) {
            System.out.println("EXPLOTÓ EL CLIENTE: " + e.getMessage());
            e.printStackTrace(); // Esto te dirá si es conexión (Connection Refused) o lógica.
            throw e; // Relanzar para que lo agarre tu GlobalExceptionHandler
        }
    }

    @Override
    public PageResponseInputDTO<HechoInputDTO> mostrarHechosDeUsuario(Long idUsuario, int page, int size, String token) {
        String url = baseUrl + "/usuarios/{id_usuario}/hechos?page={page}&size={size}";

        ParameterizedTypeReference<PageResponseInputDTO<HechoInputDTO>> typeRef = new ParameterizedTypeReference<>() {};

        try {
            return apiCallerService.get(
                    url,
                    typeRef,
                    idUsuario,
                    page,
                    size
            );
        } catch (Exception e) {
            throw new ServiceException("Error al obtener hechos dinámicos del usuario: " + e.getMessage());
        }
    }

    private HechoCreacionOutputDTO instanciarHechoCreacionDesdeFormulario(FormularioCreacionDTO formulario) {
        return new HechoCreacionOutputDTO(formulario.getTitulo(), formulario.getDescripcion(),formulario.getCategoriaId(),formulario.getLatitud(), formulario.getLongitud(),
                formulario.getCiudadId(), formulario.getFechaAcontecimiento(), formulario.getTipo_multimedia(), formulario.getContenido_multimedia(), formulario.getIdUsuario());
    }

    //---------------------------------MODERACION-------------------------------------------------
    public List<HechoInputDTO> mostrarHechosNuevos(String token){
        try {
            String url = baseUrl + "/hechosNuevos";
            return apiCallerService.getList(url, HechoInputDTO.class);
        } catch (WebClientResponseException e) {
            throw new ServiceException("Error del servidor: " + e.getStatusCode());
        } catch (Exception e) {
            throw new ServiceException("Error al obtener las métricas: " + e.getMessage());
        }
    }

    public Boolean aceptarHecho(Long id, AceptacionHechoInputDTO aceptacionHecho, String token){

        String url = baseUrl + "/hechos/{id}/aceptacion";

        try {
            return apiCallerService.patch(
                    url,                    // La URL con {id}
                    aceptacionHecho,        // El cuerpo (Body)
                    Boolean.class,          // Lo que esperamos de vuelta
                    id                      // La variable que reemplaza a {id}
            );
        //} catch (SesionExpiradaException e) {
            //throw e; // Dejar pasar para redirigir al login
        } catch (Exception e) {
            // Envolver otros errores
            throw new ServiceException("Error al aceptar el hecho: " + e.getMessage());
        }
    }

    @Override
    public ModificacionOutputDTO modificarHecho(Long id, ModificacionFormularioDTO modificacion, String token){
        String url = baseUrl + "/hechos/{id}";

        try {
            return apiCallerService.put(
                    url,                           // URL con {id}
                    modificacion,                  // Body
                    ModificacionOutputDTO.class,   // Respuesta esperada
                    id                             // Variable que reemplaza a {id}
            );

        //} catch (SesionExpiradaException e) {
          //  throw e; // Importante para la redirección al login
        } catch (Exception e) {
            throw new ServiceException("Error del servidor: " + e.getMessage());
        }
    }

    @Override
    public HechoInputDTO obtenerHecho(Long id) {
        String url = baseUrl + "/hechos/{id}";

        try {
            return apiCallerService.get(
                    url,
                    HechoInputDTO.class,
                    id // Variable que reemplaza el {id} en la URL
            );
       // } catch (SesionExpiradaException e) {
            //throw e; // Dejar pasar para redirigir al login
        } catch (Exception e) {
            throw new ServiceException("Error al obtener el hecho: " + e.getMessage());
        }
    }

    @Override
    public List<ModificacionListInputDTO> obtenerHechosModificados(String token){
        String url = baseUrl + "/hechos/modificados";
        try {
            return apiCallerService.getList(
                    url,
                    ModificacionListInputDTO.class
            );

        //} catch (SesionExpiradaException e) {
            //throw e; // Dejar pasar para redirigir
        } catch (Exception e) {
            throw new ServiceException("Error al obtener los hechos modificados: " + e.getMessage());
        }
    }

    @Override
    public ModificacionDetalleInputDTO obtenerDetalleComparacion(Long idModificacion, String token){
        try {
            String url = baseUrl + "/hechos/{idModificacion}/detalle";
            return apiCallerService.get(url,
                    ModificacionDetalleInputDTO.class,
                    idModificacion
            );

        }catch (WebClientResponseException e){
            throw new ServiceException("Error al obtener detalle del hecho Modificado: " + e.getStatusCode() + " " + e.getMessage());
        }
    }

    @Override
    public HechoInputDTO procesarModificacion( Long modificacionId, DevolucionModificacionInputDTO devolucionModificacion, String token){
        try {
            String url = baseUrl + "/hechos/modificacion/{modificacionId}";

            return apiCallerService.put(url,
                    devolucionModificacion,
                    HechoInputDTO.class,
                    modificacionId
            );

        }catch (WebClientResponseException e){
            throw new ServiceException("Error al obtener devolucion Modificado: " + e.getStatusCode() + " " + e.getMessage());
        }
    }
}
