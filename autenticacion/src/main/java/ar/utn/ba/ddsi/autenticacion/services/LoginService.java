package ar.utn.ba.ddsi.autenticacion.services;

import ar.utn.ba.ddsi.autenticacion.dtos.UsuarioRolesPermisosDTO;
import ar.utn.ba.ddsi.autenticacion.exceptions.NotFoundException;
import ar.utn.ba.ddsi.autenticacion.models.entities.Usuario;
import ar.utn.ba.ddsi.autenticacion.models.entities.usuarios.Permiso;
import ar.utn.ba.ddsi.autenticacion.models.entities.usuarios.Rol;
import ar.utn.ba.ddsi.autenticacion.models.repositories.UsuariosRepository;
import ar.utn.ba.ddsi.autenticacion.utils.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LoginService {

    private final UsuariosRepository usuariosRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public LoginService(UsuariosRepository usuariosRepository) {
        this.usuariosRepository = usuariosRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public Usuario autenticarUsuario(String username, String password) {
        Optional<Usuario> usuarioOpt = usuariosRepository.findByUsuario(username);

        if (usuarioOpt.isEmpty()) {
            throw new NotFoundException("Usuario", username);
        }

        Usuario usuario = usuarioOpt.get();

        // Verificar la contraseña usando BCrypt
        if (!passwordEncoder.matches(password, usuario.getContrasenia())) {
            throw new NotFoundException("Usuario", username);
        }

        return usuario;
    }

    /*
    public String generarAccessToken(String username, Rol rol, List<Permiso> permisos) {
        return JwtUtil.generarAccessToken(username, rol, permisos);
    }
    */

    /*
    public String generarRefreshToken(String username, Rol rol, List<Permiso> permisos) {
        return JwtUtil.generarRefreshToken(username, rol, permisos);
    }
     */

    public String generarAccessToken(String username, Long id, Rol rol, List<Permiso> permisos) {
        // Pasamos el ID al util
        return JwtUtil.generarAccessToken(username, id, rol, permisos);
    }

    public String generarRefreshToken(String username, Long id, Rol rol, List<Permiso> permisos) {
        return JwtUtil.generarRefreshToken(username, id, rol, permisos);
    }



    public UsuarioRolesPermisosDTO obtenerRolesYPermisosUsuario(String username) {
        Optional<Usuario> usuarioOpt = usuariosRepository.findByUsuario(username);

        if (usuarioOpt.isEmpty()) {
            throw new NotFoundException("Usuario", username);
        }

        Usuario usuario = usuarioOpt.get();

        return UsuarioRolesPermisosDTO.builder()
                .username(usuario.getUsuario())
                .rol(usuario.getRol())
                .permisos(usuario.getPermisos())
                .build();
    }
}