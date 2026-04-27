package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.dtos.input.agregador.*;
import ar.edu.utn.frba.dds.dtos.output.agregador.*;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IColeccionServices
{
    PageResponseAgregadorDTO<ColeccionOutputDTO> obtenerColeccionesDatos(Pageable pageable);

    ColeccionOutputDTO crearColeccion(CreacionDeColeccionDTO creacionDeColeccionDTO, Long idUsuario);

    void asignarAlgoritmoConsenso(String coleccion_handle, AsignarAlgoritmoConsensoDTO algoritmoDeConsenso);

    ColeccionDataInputDTO obtenerColeccion(String coleccion_handle);

    PageResponseAgregadorDTO<HechoOutputDTO> obtenerHechosAsociados(String handle, Pageable pageable);

    PageResponseAgregadorDTO<HechoOutputDTO> obtenerHechosConsensuados(String handle, Pageable pageable);

    void agregarCriterioAcoleccion(CriterioInputDTO criterio, String handle);

    List<CriterioOutputDTO> listarCriteriosPorColeccion(String handle);

    void eliminarCriterioDeColeccion(String coleccion_handle, CriterioEliminacionDTO criterio);



    PageResponseAgregadorDTO<ColeccionDataInputDTO> listarColecciones(Pageable page);

    void eliminarColeccion(String handle, Long id);

    ColeccionOutputDTO actualizarColeccion(ActualizarColeccionInputDTO actualizarColeccionInputDTO, String handle);



    List<HechoOutputDTO> obtenerTodosLosHechosPorColeccion(String handle);

    List<HechoOutputDTO> filtrarHechosDeColeccion(String handle, List<CriterioInputDTO> criterios); //7

}

