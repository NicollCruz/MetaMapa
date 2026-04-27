package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.dinamica_entities.dtos.input.*;
import ar.edu.utn.frba.dds.dinamica_entities.dtos.output.HechoOutputDTO;
import ar.edu.utn.frba.dds.dinamica_entities.dtos.output.ModificacionDetalleOutputDTO;
import ar.edu.utn.frba.dds.dinamica_entities.dtos.output.ModificacionListOutputDTO;
import ar.edu.utn.frba.dds.dinamica_entities.dtos.output.ModificacionOutputDTO;
import ar.edu.utn.frba.dds.usuarios_entities.Etiqueta;
import ar.edu.utn.frba.dds.usuarios_entities.Ubicaciones.Ciudad;
import ar.edu.utn.frba.dds.usuarios_entities.Ubicaciones.Provincia;
import ar.edu.utn.frba.dds.usuarios_entities.usuarios.Usuario;

import java.util.List;

public interface IHechoServiceNEW {
    // Métodos de creación y obtención de hechos
    HechoOutputDTO crearHecho(HechoInputDTO hechoInputDTO);

    // NOTE: Fo
    List<HechoFuenteInputDTO> obtenerHechosAgregador();

    List<HechoOutputDTO> obtenerTodosLosHechos();

    List<HechoFuenteInputDTO> obtenerHechosPorUsuario( Long idUsuario);

    HechoOutputDTO obtenerHecho(Long hechoId);

    // Métodos relacionados con nuevos hechos creados y su aceptación
    List<HechoOutputDTO> obtenerHechosNuevos();

    int obtenerCantidadDeHechosPendientes();

    Boolean aceptacionHecho(Long hechoId, AceptacionHechoInputDTO aceptacionHechoInputDTO);

    // Métodos relacionados con la modificación de un hecho
    ModificacionOutputDTO modificarHecho(Long hechoId, ModificacionInputDTO modificacionInputDTO);

    List<ModificacionOutputDTO> obtenerModificaciones(Long usuarioId);

    HechoOutputDTO devolucionModificacion(Long hechoId, DevolucionModificacionInputDTO devolucionModificacionInputDTO);

    List<ModificacionListOutputDTO> obtenerHechosModificados();

    ModificacionDetalleOutputDTO obtenerDetalleModificaion(Long modificacionId);

    void reasignarCoordenadasHechos();
}
