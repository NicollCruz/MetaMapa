package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.config.UsuarioPrincipal;
import ar.edu.utn.frba.dds.dtos.input.agregador.*;
import ar.edu.utn.frba.dds.dtos.output.agregador.*;
import ar.edu.utn.frba.dds.dtos.output.fuenteProxy.ApiResponse;
import ar.edu.utn.frba.dds.services.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/administrativo")
public class AgregadorAdministrativoController {
    private final IAgregadorService agregadorService;
    private final IColeccionServices coleccionService;
    private final ISolicitudService solicitudService;

    public AgregadorAdministrativoController(IAgregadorService agregadorService,
                                             IColeccionServices coleccionesService,
                                             ISolicitudService  solicitudService,
                                             IHechoService hechoService) {
        this.agregadorService = agregadorService;
        this.coleccionService = coleccionesService;
        this.solicitudService = solicitudService;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "service", "fuente-agregador-en-funcionamiento",
                "timestamp", System.currentTimeMillis()
        );
    }

    // ------------ [ CRUD Operations ] ------------
    @GetMapping("/colecciones/data")
    public PageResponseAgregadorDTO<ColeccionOutputDTO> obtenerColecciones(@RequestParam(defaultValue = "0") @Min(0) int page,
                                                 @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {

        Pageable pageable = PageRequest.of(page, size);
        return coleccionService.obtenerColeccionesDatos(pageable);
    }


    //Create
    @PostMapping("/colecciones")
    public ColeccionOutputDTO crearColeccion(@Valid @RequestBody CreacionDeColeccionDTO creacionDeColeccionDTO,
                                             Authentication authentication)
    {
        System.out.println("Agregador recibió POST /colecciones");
        System.out.println("DTO: " + creacionDeColeccionDTO);
        System.out.println("Criterios: " + creacionDeColeccionDTO.getCriterios());
        System.out.println("Auth: " + authentication);

        // --- ZONA DE DEBUG ---
        System.out.println("================= DEBUG CONTROLLER =================");
        System.out.println("1. Nombre (getName): " + authentication.getName());

        Object principal = authentication.getPrincipal();
        System.out.println("2. Clase del Principal: " + principal.getClass().getName());
        System.out.println("3. Valor del Principal: " + principal);

        System.out.println("4. Autoridades (Roles): " + authentication.getAuthorities());
        System.out.println("====================================================");

        UsuarioPrincipal usuario = (UsuarioPrincipal) authentication.getPrincipal();
        Long idUsuario = usuario.getId();

        return coleccionService.crearColeccion(creacionDeColeccionDTO, idUsuario);
    }

    //Update 1
    @PutMapping("/colecciones/{coleccion_handle}")//Update
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ColeccionOutputDTO actualizarColeccion(@PathVariable String coleccion_handle, @Valid @RequestBody ActualizarColeccionInputDTO datos) {
        System.out.println("----------------ENTRE AL CONTROLLER DE AGREGADOR----------------------------");
        return coleccionService.actualizarColeccion(datos, coleccion_handle);
    }

    //Update 2
    @PatchMapping("/colecciones/{coleccion_handle}/criterio")
    public Mono<ResponseEntity<Void>> agregarCriterioColeccion(@Valid @RequestBody CriterioInputDTO criterio, @PathVariable String coleccion_handle)
    {
        coleccionService.agregarCriterioAcoleccion(criterio, coleccion_handle);
        return Mono.just(new ResponseEntity<>(HttpStatus.ACCEPTED));
    }

    @GetMapping("/colecciones/{coleccion_handle}/criterio")
    public Mono<List<CriterioOutputDTO>> listarCriterioColeccion(@PathVariable String coleccion_handle){
        return Mono.just(coleccionService.listarCriteriosPorColeccion(coleccion_handle));
    }

    //Update 3
    @DeleteMapping("/colecciones/{coleccion_handle}/criterio")
    public Mono<ResponseEntity<Void>> eliminarCriterioColeccion(@Valid @RequestBody CriterioEliminacionDTO criterioEliminacionDTO,
                                                                @PathVariable String coleccion_handle){
        coleccionService.eliminarCriterioDeColeccion(coleccion_handle, criterioEliminacionDTO);
        return Mono.just(new ResponseEntity<>(HttpStatus.NO_CONTENT));
    }

    //Update 4
    @PatchMapping("/colecciones/{coleccion_handle}")
    public String asignarAlgoritmoConsenso(@PathVariable String coleccion_handle, @Valid @RequestBody AsignarAlgoritmoConsensoDTO datos ) {
        coleccionService.asignarAlgoritmoConsenso(coleccion_handle,datos);
        return coleccion_handle;
    }

    //DeleteTODO: OCULTAR
    @DeleteMapping("/colecciones/{coleccion_handle}")
    public Mono<ResponseEntity<Void>> eliminarColeccion(@PathVariable String coleccion_handle,
                                                        Authentication authentication) {
        UsuarioPrincipal usuario = (UsuarioPrincipal) authentication.getPrincipal();
        Long idUsuario = usuario.getId();
        System.out.println(idUsuario);
        coleccionService.eliminarColeccion(coleccion_handle, idUsuario);
        return Mono.just(new ResponseEntity<>(HttpStatus.NO_CONTENT));
    }

    // ------------ ------------ ------------ ------------ ------------

    @GetMapping("/colecciones/{coleccion_handle}/hechos")
    public List<HechoOutputDTO> obtenerHechos(@PathVariable String coleccion_handle) {
        return coleccionService.obtenerTodosLosHechosPorColeccion(coleccion_handle);
    }

    @PostMapping("/categorias")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public CategoriaOutputDTO crearCategoria(@Valid @RequestBody CategoriaInputDTO categoriaNueva){
        return agregadorService.crearCategoria(categoriaNueva);
    }

    @GetMapping("/solicitudes")
    public List<SolicitudOutputDTO> obtenerSolicitudes() {
        return solicitudService.obtenerSolicitudes();
    }

    @PatchMapping("/solicitud/{idSolicitud}")
    public ResponseEntity<Boolean> actualizarEstadoSolicitud(@Valid @RequestBody ActualizarEstadoSolicitudInputDTO actualizarEstadoSolicitudInputDTO,
                                                             @PathVariable Long idSolicitud) {
        try {

            switch (actualizarEstadoSolicitudInputDTO.getEstado()) {
                case APROBADO:
                    System.out.println("Aprobado");
                    solicitudService.aceptarSolicitud(idSolicitud, actualizarEstadoSolicitudInputDTO.getAdministradorId());
                    break;
                case RECHAZADO:
                    System.out.println("Rechazado");
                    solicitudService.rechazarSolicitud(idSolicitud, actualizarEstadoSolicitudInputDTO.getAdministradorId());
                    break;
                default:
                    return new ResponseEntity<>(false, HttpStatus.BAD_REQUEST);
            }
            return new ResponseEntity<>(true, HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<>(false, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/fuentes")
    public List<FuenteOutputDTO> obtenerFuentes() {
        return agregadorService.obtenerFuentes();
    }

}
