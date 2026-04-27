package ar.utn.ba.ddsi.autenticacion.services;


import ar.utn.ba.ddsi.autenticacion.dtos.UsuarioInputDTO;
import ar.utn.ba.ddsi.autenticacion.dtos.UsuarioModoNavegacionUpdateDTO;
import ar.utn.ba.ddsi.autenticacion.dtos.UsuarioOutputDTO;
import ar.utn.ba.ddsi.autenticacion.dtos.UsuarioRolUpdateDTO;
import ar.utn.ba.ddsi.autenticacion.exceptions.NotFoundException;
import ar.utn.ba.ddsi.autenticacion.exceptions.UsernameAlreadyExistException;
import ar.utn.ba.ddsi.autenticacion.exceptions.ValidationException;
import ar.utn.ba.ddsi.autenticacion.models.entities.Usuario;
import ar.utn.ba.ddsi.autenticacion.models.entities.usuarios.ModoNavegacion;
import ar.utn.ba.ddsi.autenticacion.models.entities.usuarios.Rol;
import ar.utn.ba.ddsi.autenticacion.models.repositories.UsuariosRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UsuarioService implements IUsuarioService
{
    private final UsuariosRepository usuariosRepository;
    private final BCryptPasswordEncoder encoder;

    public UsuarioService(UsuariosRepository usuariosRepository) {
        this.usuariosRepository = usuariosRepository;
        this.encoder = new BCryptPasswordEncoder();
    }


    @Transactional
    @Override
    public UsuarioOutputDTO registrarUsuario(UsuarioInputDTO usuario) {
        this.validarInput(usuario);

        String passwordEncriptada = encoder.encode(usuario.getContrasenia());

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.registrarse(usuario.getNombre(), usuario.getApellido(), usuario.getFechaNacimiento(),
                usuario.getUsuario(), passwordEncriptada, false);

        Rol rol = Rol.CONTRIBUYENTE; // TODO: Refactorizar.

        ModoNavegacion modoNavegacion = ModoNavegacion.IRRESTRICTA; // TODO: Refactorizar.

        nuevoUsuario.setRol(rol);

        nuevoUsuario.setModoNavegacion(modoNavegacion);

        usuariosRepository.save(nuevoUsuario);

        System.out.println("TERMINAMOS JEJEJEJ");
        
        return usuarioADTO(nuevoUsuario);
    }

    @Transactional
    @Override
    public UsuarioOutputDTO eliminarUsuario(Long idEliminado)
    {
        Usuario usuarioEliminado = this.obtenerUsuarioRepo(idEliminado);

        usuarioEliminado.desactivar();

        usuariosRepository.save(usuarioEliminado);

        return usuarioADTO(usuarioEliminado);
    }


    @Override
    public List<UsuarioOutputDTO> listarUsuarios() {
        List<Usuario> usuarios = usuariosRepository.usuariosActivos();
        return usuarios.stream().map(this::usuarioADTO).collect(Collectors.toList());
    }

    @Override
    public UsuarioOutputDTO obtenerUsuario(Long id) {
        Usuario usuario = obtenerUsuarioRepo(id);
        return usuarioADTO(usuario);
    }

    @Transactional
    @Override
    public UsuarioOutputDTO actualizarRol(Long id, UsuarioRolUpdateDTO nuevoRol){
        Usuario usuario = obtenerUsuarioRepo(id);

        Rol rol = obtenerRol(nuevoRol.getRol());

        usuario.setRol(rol);

        usuariosRepository.save(usuario);

        return usuarioADTO(usuario);
    }

    @Transactional
    @Override
    public UsuarioOutputDTO actualizarModoNavegacion(Long id, UsuarioModoNavegacionUpdateDTO nuevoModoNavegacion){
        Usuario usuario = obtenerUsuarioRepo(id);

        ModoNavegacion modoNavegacion = obtenerModoNavegacion(nuevoModoNavegacion.getModoNavegacion());

        usuario.setModoNavegacion(modoNavegacion);

        usuariosRepository.save(usuario);

        return usuarioADTO(usuario);
    }

    // Para encapsular comportamiento repetido
    private Usuario obtenerUsuarioRepo(Long id){
        Usuario usuario = usuariosRepository.encontrarUsuarioActivo(id).orElse(null);
        if( Objects.isNull(usuario) )
        {
            throw new NotFoundException("Usuario inexistente", Objects.toString(id));
        }
        return usuario;
    }

    private UsuarioOutputDTO usuarioADTO(Usuario usuario)
    {
        return new UsuarioOutputDTO(usuario.getNombre(), usuario.getApellido(), usuario.getFechaDeNacimiento());
    }

    // *-------------------------------------------------*

    // Acá incluiremos las validaciones de negocio que vayan surgiendo a futuro
    private void validarInput(UsuarioInputDTO usuario)
    {
        List<String> errores = new ArrayList<>();

        if ( validarFechaDeNacimiento(usuario.getFechaNacimiento()))
        {
            errores.add("La fecha de nacimiento no puede ser posterior a hoy.");
        }

        Usuario usuarioExistente = usuariosRepository.findByUsuario(usuario.getUsuario()).orElse(null);

        if( usuarioExistente != null  )
        {
            System.out.println("¡Usuario ya existente!");
            throw new UsernameAlreadyExistException("El nombre de usuario ya existe en el sistema.");
        }
        /*
        if ( !validarRol(usuario.getRol())) {
            errores.add("Debe introducir un rol válido.");
        }
         */

        /*
        if ( !validarModoNavegacion(usuario.getModoNavegacion())) {
            errores.add("Debe introducir un modo de navegación válido.");
        }
         */
        if (!errores.isEmpty()) {
            throw new ValidationException("Errores de validación: " + String.join("\n", errores));
        }
    }

    private Boolean validarFechaDeNacimiento(LocalDate fechaNacimiento)
    {
        LocalDate hoy = LocalDate.now();
        return fechaNacimiento.isAfter(hoy);
    }

    private Boolean validarRol(String rol) {
        return rol != null && Arrays.stream(Rol.values()).anyMatch(rolEnum -> rolEnum.name().equals(rol));
    }

    private Boolean validarModoNavegacion(String modoNavegacion) {
        return modoNavegacion != null && Arrays.stream(ModoNavegacion.values()).anyMatch(rolEnum -> rolEnum.name().equals(modoNavegacion));
    }

    private Rol obtenerRol(String rol) {
        try {
            return Rol.valueOf(rol);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new NotFoundException("Rol inexistente.", rol);
        }
    }

    private ModoNavegacion obtenerModoNavegacion(String modoNavegacion) {
        try {
            return ModoNavegacion.valueOf(modoNavegacion);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new NotFoundException("Modo navegacion inexistente.", modoNavegacion);
        }
    }

}
