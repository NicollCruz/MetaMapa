package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.dinamica_entities.UsuarioPrincipal;
import ar.edu.utn.frba.dds.dinamica_entities.dtos.input.*;
import ar.edu.utn.frba.dds.dinamica_entities.dtos.output.*;
import ar.edu.utn.frba.dds.exceptionHandler.ServiceValidationException;
import ar.edu.utn.frba.dds.services.IHechoServiceNEW;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.function.EntityResponse;
import reactor.core.publisher.Mono;

import javax.swing.text.html.parser.Entity;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/fuente-dinamica")
public class FuenteDinamicaController {
    private final IHechoServiceNEW hechoServiceNEW;

    public FuenteDinamicaController(IHechoServiceNEW hechoServiceNEW) {
        this.hechoServiceNEW = hechoServiceNEW;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "service", "fuente-dinamica",
                "timestamp", System.currentTimeMillis()
        );
    }

    @PostMapping("/hechos")
    public Mono<HechoOutputDTO> crearHecho(@Valid @RequestBody HechoInputDTO hechoInputDTO) {

        return Mono.just(hechoServiceNEW.crearHecho(hechoInputDTO));
    }

    @GetMapping("/hechos")
    public ResponseEntity<PageResponseDTO> obtenerHechos(@RequestParam(defaultValue = "0") @Min(0) int page,
                                                         @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        List<HechoFuenteInputDTO> hechos = hechoServiceNEW.obtenerHechosAgregador();
        return respuestaHechosPaginados(page, size, hechos);
    }

    @GetMapping("/usuarios/{id_usuario}/hechos")
    @PreAuthorize("hasRole('CONTRIBUYENTE')")
    public ResponseEntity<PageResponseDTO> obtenerHechosPorUsuario(
            @AuthenticationPrincipal UsuarioPrincipal usuarioLogueado,
            @PathVariable("id_usuario") Long idUsuario,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        Long idUsuarioRequest = usuarioLogueado.getId();
        if (Objects.equals(idUsuarioRequest, idUsuario)) {
            List<HechoFuenteInputDTO> hechos = hechoServiceNEW.obtenerHechosPorUsuario(idUsuario);
            return respuestaHechosPaginados(page, size, hechos);
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    private ResponseEntity<PageResponseDTO> respuestaHechosPaginados(int page, int size,
                                                                     List<HechoFuenteInputDTO> hechos) {
        int start = page * size;
        int end = Math.min(start + size, hechos.size());

        List<HechoFuenteInputDTO> sublist = start >= hechos.size()
                ? List.of()
                : hechos.subList(start, end);

        PageResponseDTO response = new PageResponseDTO(
                page,
                size,
                hechos.size(),
                (long) Math.ceil((double) hechos.size() / size),
                sublist
        );

        return ResponseEntity.ok(response);
    }

    // Obtener hecho concreto
    @GetMapping("/hechos/{id}")
    public Mono<HechoOutputDTO> obtenerHecho(@PathVariable Long id) {
        return Mono.just(hechoServiceNEW.obtenerHecho(id));
    }

    //para el panel de admin
    @GetMapping("/hechos/pendientes")
    public int obtenerHechosPendientes() {
        return hechoServiceNEW.obtenerCantidadDeHechosPendientes();
    }

    // NOTE -> Versión vieja de obtener los hechos, solo usar si se quiere visualizar pocos campos -- Al ser vieja no implementa paginado.
    @GetMapping("/hechos/viejo")
    public Mono<List<HechoOutputDTO>> obtenerHechoss() {
        return Mono.just(hechoServiceNEW.obtenerTodosLosHechos());
    }

    // ------------------------- Obtener hechos nuevos de contribuyentes

    @GetMapping("/hechosNuevos")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<HechoOutputDTO> obtenerHechos() {
        return hechoServiceNEW.obtenerHechosNuevos();
    }


    @PatchMapping("/hechos/{id}/aceptacion")
    public Boolean cambiarEstado(@PathVariable Long id,
                                 @Valid @RequestBody AceptacionHechoInputDTO aceptacionHechoInputDTO) {
        return hechoServiceNEW.aceptacionHecho(id, aceptacionHechoInputDTO);
    }

    //---------------------------------------------------------------------------------------------------
    @PutMapping("/hechos/{id}")
    @PreAuthorize("hasRole('CONTRIBUYENTE')")
    public ModificacionOutputDTO modificarHecho(@PathVariable Long id,
                                                      @Valid @RequestBody ModificacionInputDTO modificacionInputDTO) {
        return hechoServiceNEW.modificarHecho(id, modificacionInputDTO);
    }

    @GetMapping("/hechos/modificaciones/{usuarioId}")
    public Mono<List<ModificacionOutputDTO>> obtenerModificaciones(@PathVariable Long usuarioId) {
        return Mono.just(hechoServiceNEW.obtenerModificaciones(usuarioId));
    }

    @PutMapping("/hechos/modificacion/{modificacionId}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public HechoOutputDTO devolucionModificacion(@PathVariable Long modificacionId,
                                                 @Valid @RequestBody DevolucionModificacionInputDTO  devolucionModificacionInputDTO,
                                                 @AuthenticationPrincipal UsuarioPrincipal usuarioLogueado) {
        if(Objects.equals(usuarioLogueado.getId(), devolucionModificacionInputDTO.getAdministradorId())) {
            return hechoServiceNEW.devolucionModificacion(modificacionId, devolucionModificacionInputDTO);
        } else {
            throw new ServiceValidationException("Administrador no coincidente");
        }
    }

    @GetMapping("/hechos/modificados")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<ModificacionListOutputDTO> obtenerHechosModificados() {
        return hechoServiceNEW.obtenerHechosModificados();
    }

    @GetMapping("/hechos/{idModificacion}/detalle")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ModificacionDetalleOutputDTO obtenerDetalleModificacion(@PathVariable Long idModificacion) {

        return hechoServiceNEW.obtenerDetalleModificaion(idModificacion);
    }

    // ----------------EXTRA---------------------
    @PutMapping("/hechos/reasignacion")
    public void asignacion() {
        hechoServiceNEW.reasignarCoordenadasHechos();
    } // NOTE: Este endpoint es para reasignar latitudes y longitudes de los hechos basados en su ciudad
}
