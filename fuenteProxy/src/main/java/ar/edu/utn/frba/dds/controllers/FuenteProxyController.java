package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.ExceptionHandlers.ServiceValidationException;
import ar.edu.utn.frba.dds.models.dtos.input.ConfigurarFuenteInputDTO;
import ar.edu.utn.frba.dds.models.dtos.output.*;
import ar.edu.utn.frba.dds.models.dtos.input.SolicitudInputDTO;
import ar.edu.utn.frba.dds.models.dtos.input.FuenteInputDTO;
import ar.edu.utn.frba.dds.services.IFuenteProxyService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/fuente-proxy")
public class FuenteProxyController {

    private final IFuenteProxyService fuenteProxyService;

    public FuenteProxyController(IFuenteProxyService fuenteProxyService) {
        this.fuenteProxyService = fuenteProxyService;
    }


    @PostMapping("/configuracion")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponse<String>> configurarFuente(
            @RequestBody ConfigurarFuenteInputDTO dto) {

        try {
            fuenteProxyService.configurarFuente(dto.getNombreClave());

            return ResponseEntity.ok(new ApiResponse<>(
                    true,
                    "Fuente configurada correctamente",
                    dto.getNombreClave(),
                    HttpStatus.OK.value()
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(
                            false,
                            "Error al configurar fuente: " + e.getMessage(),
                            null,
                            HttpStatus.BAD_REQUEST.value()
                    ));
        }
    }


    @GetMapping("/configuracion")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<FuenteUsadaOutputDTO> obtenerFuente() {
        try {
            return ResponseEntity.ok(fuenteProxyService.obtenerFuenteActual());
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }


    @GetMapping("/fuentes")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<FuenteOutputDTO>> fuentes() {
        List<FuenteOutputDTO> lista = fuenteProxyService.buscarTodasLasFuentes();
        return ResponseEntity.ok(lista);
    }


    @PostMapping("/fuentes")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponse<Long>> agregarFuente(
            @RequestBody FuenteInputDTO fuente) {

        Long id = fuenteProxyService.agregarFuente(fuente);

        ApiResponse<Long> response = new ApiResponse<>(
                true,
                "Fuente agregada con éxito",
                id,
                HttpStatus.CREATED.value()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }



    @DeleteMapping("/fuentes/{id}")
    public Mono<ResponseEntity<Void>> eliminarFuente(@PathVariable("id") Long id) {
        return null;
    }

    //-----------------------------------------------------------
    @GetMapping("/hechos/{id}")
    public Mono<ResponseEntity<PageResponseDTO>> hechoPorId(@PathVariable String id,
                                                 @RequestParam(defaultValue = "0") @Min(0) int page,
                                                 @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {

        return fuenteProxyService.obtenerHechoPorId(Long.parseLong(id))
                .map(hecho -> List.of(hecho))
                .flatMap(hechos -> respuestaHechosPaginados(page, size, hechos))
                .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()));

    }

    @GetMapping("/hechos")
    public Mono<ResponseEntity<PageResponseDTO>> obtenerHechos(
            @RequestParam(defaultValue = "0") @Min(0)int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String fechaRDesde,
            @RequestParam(required = false) String fechaRHasta,
            @RequestParam(required = false) String fechaADesde,
            @RequestParam(required = false) String fechaAHasta,
            @RequestParam(required = false) String ubicacion) {

        LocalDate fechaReporteDesde = parseFecha(fechaRDesde);

        LocalDate fechaReporteHasta = parseFecha(fechaRHasta);

        LocalDate fechaAcontecimientoDesde = parseFecha(fechaADesde);

        LocalDate fechaAcontecimientoHasta = parseFecha(fechaAHasta);
        try {
            return fuenteProxyService.obtenerTodosLosHechos(page, size,
                    categoria,
                    fechaReporteDesde,
                    fechaReporteHasta,
                    fechaAcontecimientoDesde,
                    fechaAcontecimientoHasta,
                    ubicacion
            ).map(ResponseEntity::ok);
        } catch( ServiceValidationException e) {
            ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
        return null;
    }


    private Mono<ResponseEntity<PageResponseDTO>> respuestaHechosPaginados(int page, int size,

                                                                           List<HechoFuenteOutputDTO> hechos) {
        PageResponseDTO response = new PageResponseDTO(
                page,
                size,
                hechos.size(), // total en esta página
                -1L,           // si no sabés el total global, podés dejarlo en -1 o null
                hechos
        );

        return Mono.just(ResponseEntity.ok(response));

    }

    @GetMapping("/colecciones")
    public Mono<List<ColeccionOutputDTO>> colecciones(){
        return fuenteProxyService.obtenerColecciones();
    }

    @GetMapping("/colecciones/{identificador}/hechos")
    public Mono<List<HechoFuenteOutputDTO>> hechosPorColeccion(
            @PathVariable String identificador,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String fechaRDesde,
            @RequestParam(required = false) String fechaRHasta,
            @RequestParam(required = false) String fechaADesde,
            @RequestParam(required = false) String fechaAHasta,
            @RequestParam(required = false) String ubicacion){

        LocalDate fechaReporteDesde = parseFecha(fechaRDesde);

        LocalDate fechaReporteHasta = parseFecha(fechaRHasta);

        LocalDate fechaAcontecimientoDesde = parseFecha(fechaADesde);

        LocalDate fechaAcontecimientoHasta = parseFecha(fechaAHasta);

        return fuenteProxyService.obtenerHechosPorColeccion(identificador,categoria,
                fechaReporteDesde,fechaReporteHasta,
                fechaAcontecimientoDesde,fechaAcontecimientoHasta, ubicacion);
    }

    @PostMapping("/solicitud")
    public Mono<ResponseEntity<ApiResponse<Integer>>> solicitud(@RequestBody SolicitudInputDTO solicitud){
        return fuenteProxyService.crearSolicitudEliminacion(solicitud)
                .map(codigo -> ResponseEntity.ok(new ApiResponse<>(true,
                        "Solicitud enviada", codigo, HttpStatus.OK.value())));
    }

    private LocalDate parseFecha(String valor) {
        return (valor != null && !valor.isEmpty()) ? LocalDate.parse(valor) : null;
    }
}
