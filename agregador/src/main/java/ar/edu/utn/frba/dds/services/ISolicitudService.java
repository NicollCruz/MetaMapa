package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.dtos.input.agregador.SolicitudInputDTO;
import ar.edu.utn.frba.dds.dtos.output.agregador.SolicitudOutputDTO;

import java.util.List;

public interface ISolicitudService {

    // todos pueden hacerlo
    SolicitudOutputDTO crearSolicitud(SolicitudInputDTO solicitud, Long usuario);

    // El resto de métodos solo pueden hacerse con el
    List<SolicitudOutputDTO> obtenerSolicitudes();

    void aceptarSolicitud(Long idSolicitud, Long administradorId);

    List<Object[]> obtenerSolicitudes(Long idUsuario);

    void rechazarSolicitud(Long idSolicitud, Long administradorId);
}
