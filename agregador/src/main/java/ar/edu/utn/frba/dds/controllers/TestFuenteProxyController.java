package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.dtos.input.agregador.ColeccionInputDTO;
import ar.edu.utn.frba.dds.dtos.input.agregador.HechoFuenteInputDTO;
import ar.edu.utn.frba.dds.dtos.input.agregador.PageResponseDTO;
import ar.edu.utn.frba.dds.dtos.input.fuenteProxy.ConfigurarFuenteInputDTO;
import ar.edu.utn.frba.dds.dtos.input.fuenteProxy.FuenteProxyInputDTO;
import ar.edu.utn.frba.dds.dtos.output.fuenteProxy.ApiResponse;
import ar.edu.utn.frba.dds.dtos.output.fuenteProxy.FuenteOutputDTO;
import ar.edu.utn.frba.dds.services.implementacion.clientes.ClienteFuenteProxy;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/test/proxy")
public class TestFuenteProxyController {

    private final ClienteFuenteProxy cliente;

    public TestFuenteProxyController(ClienteFuenteProxy cliente) {
        this.cliente = cliente;
    }

    @PostMapping("/configuracion")
    public Mono<ApiResponse<String>> configurarFuente(@RequestBody ConfigurarFuenteInputDTO dto) {
        return cliente.configurarFuente(dto);
    }

    @GetMapping("/fuentes")
    public Mono<List<FuenteOutputDTO>> obtenerFuentes() {
        return cliente.obtenerTodasLasFuentes();
    }

    @PostMapping("/fuentes")
    public Mono<ApiResponse<Long>> agregarFuente(@RequestBody FuenteProxyInputDTO dto) {
        return cliente.agregarFuente(dto);
    }

    @GetMapping("/hechos")
    public Mono<PageResponseDTO> obtenerHechos(
            @RequestParam(defaultValue = "0") @Min(0)int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String fechaRDesde,
            @RequestParam(required = false) String fechaRHasta,
            @RequestParam(required = false) String fechaADesde,
            @RequestParam(required = false) String fechaAHasta,
            @RequestParam(required = false) String ubicacion
    ) {
        return cliente.obtenerPaginaHechos(page,size,categoria, fechaRDesde, fechaRHasta, fechaADesde, fechaAHasta, ubicacion);
    }

//    @GetMapping("/hechos/todos")
//    public Mono<List<HechoFuenteInputDTO>> obtenerTodosLosHechos(
//            @RequestParam(required = false) String categoria,
//            @RequestParam(required = false) String fechaRDesde,
//            @RequestParam(required = false) String fechaRHasta,
//            @RequestParam(required = false) String fechaADesde,
//            @RequestParam(required = false) String fechaAHasta,
//            @RequestParam(required = false) String ubicacion
//    ) {
//        return cliente.obtenerTodosLosHechos(
//                categoria,
//                fechaRDesde,
//                fechaRHasta,
//                fechaADesde,
//                fechaAHasta,
//                ubicacion
//        );
//    }

    @GetMapping("/hechos/{id}")
    public Mono<HechoFuenteInputDTO> obtenerPorId(@PathVariable Long id) {
        return cliente.obtenerHechoPorId(id);
    }

    @GetMapping("/colecciones")
    public Mono<List<ColeccionInputDTO>> obtenerColecciones() {
        return cliente.obtenerColecciones();
    }

    @GetMapping("/colecciones/{id}/hechos")
    public Mono<List<HechoFuenteInputDTO>> obtenerPorColeccion(
            @PathVariable String id,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String fechaRDesde,
            @RequestParam(required = false) String fechaRHasta,
            @RequestParam(required = false) String fechaADesde,
            @RequestParam(required = false) String fechaAHasta,
            @RequestParam(required = false) String ubicacion
    ) {
        return cliente.obtenerHechosPorColeccion(id, categoria, fechaRDesde, fechaRHasta, fechaADesde, fechaAHasta, ubicacion);
    }
}