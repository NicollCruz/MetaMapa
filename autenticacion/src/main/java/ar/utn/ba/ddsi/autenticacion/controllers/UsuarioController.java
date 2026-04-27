package ar.utn.ba.ddsi.autenticacion.controllers;


import ar.utn.ba.ddsi.autenticacion.dtos.UsuarioInputDTO;
import ar.utn.ba.ddsi.autenticacion.dtos.UsuarioModoNavegacionUpdateDTO;
import ar.utn.ba.ddsi.autenticacion.dtos.UsuarioOutputDTO;
import ar.utn.ba.ddsi.autenticacion.dtos.UsuarioRolUpdateDTO;
import ar.utn.ba.ddsi.autenticacion.services.IUsuarioService;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class UsuarioController {

    private final IUsuarioService usuarioService;

    public UsuarioController(IUsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // No olvidar el "Mono" para garantizar la reactividad de las operaciones
    @PostMapping("/usuarios")
    public Mono<UsuarioOutputDTO> agregarUsuario(@Valid @RequestBody UsuarioInputDTO usuario) {
        System.out.println("Agregando usuario");
        return Mono.just(usuarioService.registrarUsuario(usuario));
    }

    @DeleteMapping("/usuarios/{id}")
    public Mono<UsuarioOutputDTO> eliminarUsuario(@PathVariable Long id) {
        return Mono.just(usuarioService.eliminarUsuario(id));
    }


    // TODO: PREGUNTAR, ESTE MÉTODO SOLO DEBERÍA SER EJECUTADO POR EL ADMINISTRADOR? - POR EL MOMENTO INCLUIDO PARA PROBAR.
    @GetMapping("/usuarios")
    public Mono<List<UsuarioOutputDTO>> listarUsuarios() {
        return Mono.just(usuarioService.listarUsuarios());
    }

    @GetMapping("/usuarios/{id}")
    public Mono<UsuarioOutputDTO> obtenerUsuario(@PathVariable Long id) {
        return Mono.just(usuarioService.obtenerUsuario(id));
    }

    @PatchMapping("/usuarios/{id}/rol")
    public Mono<UsuarioOutputDTO> modificarRol(@PathVariable Long id, @RequestBody UsuarioRolUpdateDTO nuevoRol) {
        return Mono.just(usuarioService.actualizarRol(id, nuevoRol));
    }

    @PatchMapping("/usuarios/{id}/modoNavegacion")
    public Mono<UsuarioOutputDTO> modificarMdoNavegacion(@PathVariable Long id,
                                                         @RequestBody UsuarioModoNavegacionUpdateDTO nuevoModoNavegacion) {
        return Mono.just(usuarioService.actualizarModoNavegacion(id, nuevoModoNavegacion));
    }

}
