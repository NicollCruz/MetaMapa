package ar.utn.ba.ddsi.clienteLiviano.services;

import ar.utn.ba.ddsi.clienteLiviano.dto.UsuarioDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.UsuarioInputDTOAuth;

public interface IClienteLivianoAutenticadorService {
    UsuarioInputDTOAuth crearUsuario(UsuarioDTO usuario);
}
