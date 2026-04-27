package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.models.dtos.input.ArchivoCSVInputDTO;
import ar.edu.utn.frba.dds.models.dtos.input.HechoFuenteInputDTO;
import ar.edu.utn.frba.dds.models.dtos.output.ArchivoCSVOutputDTO;
import ar.edu.utn.frba.dds.models.dtos.output.PageResponseDTO;
import ar.edu.utn.frba.dds.services.IFuenteEstaticaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/fuente-estatica")
public class FuenteEstaticaController {
    private final IFuenteEstaticaService fuenteEstaticaService;

    public FuenteEstaticaController(IFuenteEstaticaService fuenteEstaticaService) {
        this.fuenteEstaticaService = fuenteEstaticaService;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "service", "fuente-estatica",
                "timestamp", System.currentTimeMillis()
        );
    }

    /*---------GESTIÓN DE HECHOS POR CSV--------------*/
    @GetMapping("/hechos")
    public Mono<ResponseEntity<PageResponseDTO>> obtenerHechos(@RequestParam(defaultValue = "0") @Min(0)int page,
                                                               @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size)
    {

        List<HechoFuenteInputDTO> hechos = fuenteEstaticaService.obtenerTodosLosHechos(); // NOTE: obtiene todos los hechos en formato comprensible para el agregador

        try {
            System.out.println("En estos momentos nos encontramos en la fuente:");
            System.out.println(hechos.get(0).getTipo());
        } catch (Exception ignored) {
        }

        return respuestaHechosPaginados(page, size, hechos);
    }

    @GetMapping("/csv/hechos/{id}")
    public Mono<ResponseEntity<PageResponseDTO>> obtenerHechosPorCSV(@PathVariable Long id,
                                                                     @RequestParam(defaultValue = "0") @Min(0) int page,
                                                                     @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        List<HechoFuenteInputDTO> hechos = fuenteEstaticaService.obtenerHechosPorCSV(id);

        if (hechos == null) {
            return Mono.just(ResponseEntity.notFound().build());
        }

        try {
            System.out.println("//* Nos encontramos en obtención de hechos por csv *//");
            System.out.println("Vamos por la página " + page);
            System.out.println("Estamos transportando " + size + " elemenetos por página");
            System.out.println("En estos momentos nos encontramos en la fuente:");
            System.out.println(hechos.get(0).getTipo());
        } catch (Exception ignored) {
        }

        return respuestaHechosPaginados(page, size, hechos);
    }


    private Mono<ResponseEntity<PageResponseDTO>> respuestaHechosPaginados(int page, int size,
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

        return Mono.just(ResponseEntity.ok(response));
    }


    /*-------GESTIÓN DE ARCHIVOS CSV---------*/
    @GetMapping("/csv")
    public List<ArchivoCSVOutputDTO> obtenerArchivosCSV() {
        return fuenteEstaticaService.obtenerArchivosCSV();
    }

    @GetMapping("/csv/{id}")
    public Mono<ResponseEntity<ArchivoCSVOutputDTO>> obtenerArchivoCSV(@PathVariable("id") Long identificadorCSV) {
        ArchivoCSVOutputDTO output = fuenteEstaticaService.obtenerArchivoCSV(identificadorCSV);

        if (output == null) {
            return Mono.just(ResponseEntity.notFound().build());
        } else {
            return Mono.just(ResponseEntity.ok(output));
        }
    }

    @PostMapping("/csv")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ArchivoCSVOutputDTO agregarArchivoCSV(@Valid @RequestBody ArchivoCSVInputDTO nuevoCSV) {
        return fuenteEstaticaService.agregarArchivoCSV(nuevoCSV);
    }

    // TODO: Proteger en última instancia. Por ahora queda sin nada para debugguear.
    @DeleteMapping("/csv/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> eliminarArchivoCSV(@PathVariable("id") Long identificadorCSV) {
        try {
            fuenteEstaticaService.eliminarArchivoCSV(identificadorCSV);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
