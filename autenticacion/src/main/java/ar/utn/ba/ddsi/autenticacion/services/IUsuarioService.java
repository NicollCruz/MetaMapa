package ar.utn.ba.ddsi.autenticacion.services;

import ar.utn.ba.ddsi.autenticacion.dtos.UsuarioInputDTO;
import ar.utn.ba.ddsi.autenticacion.dtos.UsuarioModoNavegacionUpdateDTO;
import ar.utn.ba.ddsi.autenticacion.dtos.UsuarioOutputDTO;
import ar.utn.ba.ddsi.autenticacion.dtos.UsuarioRolUpdateDTO;

import java.util.List;

public interface IUsuarioService {

    UsuarioOutputDTO registrarUsuario(UsuarioInputDTO usuario);

    List<UsuarioOutputDTO> listarUsuarios();

    UsuarioOutputDTO obtenerUsuario(Long id);

    UsuarioOutputDTO actualizarRol(Long id, UsuarioRolUpdateDTO nuevoRol);

    UsuarioOutputDTO actualizarModoNavegacion(Long id, UsuarioModoNavegacionUpdateDTO nuevoModoNavegacion);

    UsuarioOutputDTO eliminarUsuario(Long idEliminado);

}

