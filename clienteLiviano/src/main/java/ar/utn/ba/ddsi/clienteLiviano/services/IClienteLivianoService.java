package ar.utn.ba.ddsi.clienteLiviano.services;

import ar.utn.ba.ddsi.clienteLiviano.dto.input.*;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.georef.CiudadInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.georef.ProvinciaInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.output.*;

import java.util.List;

public interface IClienteLivianoService {
    PageResponseInputDTO<ColeccionDataInputDTO> obtenerColecciones(int page, int size);

    PageResponseInputDTO<ColeccionDTO> obtenerColeccionesDatos(int page, int size);

    List<HechoInputDTO> obtenerTodosLosHechos(String coleccion_handle);

    public List<HechoInputDTO> obtenerHechosFiltrados(String coleccion_handle, List<CriterioInputDTO> filtros);

    List<FuenteInputDTO> obtenerFuentesDisponibles();

    HechoInputDTO obtenerHecho(Long id);

    List<Integer> obtenerSolicitudesDeCliente(long id);

    PageResponseInputDTO<HechoInputDTO> mostrarHechosDeUsuario(Long id, int page, int size, String token);

    PageResponseInputDTO<HechoInputDTO> obtenerHechoConOrigen(Long idOrigen, String fuenteOrigen);

    ColeccionDataInputDTO obtenerColeccion(String handle);

    PageResponseInputDTO<HechoInputDTO> obtenerHechosConsensuados(String handle, int page, int size);

    PageResponseInputDTO<HechoInputDTO> obtenerHechosAsociados(String handle, int page, int size);

    PageResponseInputDTO<HechoInputDTO> obtenerTodosLosHechos(int page, int size);

    // NOTE: Obtención de datos generales
    List<CategoriaInputDTO>  obtenerCategorias();

    List<ProvinciaInputDTO> obtenerProvincias();

    List<CiudadInputDTO> obtenerCiudades(Long id);

    void metodoDePrueba();

    MetricasInputDTO obtenerMetricas();

    SolicitudInputDTO crearSolicitud(CrearSolicitudOutputDTO formularioDto);

    ColeccionDTO crearColeccion(ColeccionInputDTO dto, String tokenHeader);

    ColeccionDTO editarColeccion(String id,ColeccionInputDTO dto,String tokenHeader);

    List<NombreCriterioDTO> obtenerCriterios();

    List<SolicitudInputDTO> mostrarSolicitudes(String token);

    Boolean aceptarCambioSolicitud(Long id, ActualizarEstadoSolicitudOutputDTO actualEstadoSolicitudOutputDTO, String token);

    CategoriaInputDTO crearCategoria(CategoriaOutputDTO categoriaNueva, String token);

    void eliminarColeccion(String handle);

}
