package ar.utn.ba.ddsi.clienteLiviano.services;

import ar.utn.ba.ddsi.clienteLiviano.dto.FormularioCreacionDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.*;
import ar.utn.ba.ddsi.clienteLiviano.dto.output.DevolucionModificacionInputDTO;

import java.util.List;

public interface IClienteLivianoDinamicaService {

    void crearHecho(FormularioCreacionDTO formulario);
    PageResponseInputDTO<HechoInputDTO> mostrarHechosDeUsuario (Long idUsuario, int page, int size, String token);
    List<HechoInputDTO> mostrarHechosNuevos(String token);
    Boolean aceptarHecho(Long id, AceptacionHechoInputDTO aceptacionHecho, String token);
    ModificacionOutputDTO modificarHecho(Long id, ModificacionFormularioDTO modificacion, String token);
    HechoInputDTO obtenerHecho(Long id);
    List<ModificacionListInputDTO> obtenerHechosModificados(String token);
    ModificacionDetalleInputDTO obtenerDetalleComparacion(Long idModificacion, String token);
    HechoInputDTO procesarModificacion( Long modificacionId, DevolucionModificacionInputDTO devolucionModificacion, String token);
}
