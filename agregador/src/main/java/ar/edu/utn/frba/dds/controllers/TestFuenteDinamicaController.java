package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.dtos.input.agregador.HechoFuenteInputDTO;
import ar.edu.utn.frba.dds.dtos.input.agregador.PageResponseDTO;
import ar.edu.utn.frba.dds.services.implementacion.clientes.ClienteFuenteDinamica;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/test/dinamica")
public class TestFuenteDinamicaController {

    private final ClienteFuenteDinamica cliente;

    public TestFuenteDinamicaController(ClienteFuenteDinamica cliente) {
        this.cliente = cliente;
    }

    @GetMapping("/hechos")
    public Mono<PageResponseDTO> obtenerTodos(
            @RequestParam(defaultValue = "0") @Min(0)int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return cliente.obtenerPaginaHechos(page, size);
    }
//    @GetMapping("/hechos/todos")
//    public Mono<List<HechoFuenteInputDTO>> obtenerTodosLosHechos(){
//        return cliente.obtenerTodosLosHechos();
//    }
//no devuelve hechoFuenteInputDTO de parte de Dinamica, sino HechoInputDTO
    @GetMapping("/hechos/{id}")
    public Mono<HechoFuenteInputDTO> obtenerPorId(@PathVariable Long id) {
        return cliente.obtenerHechoPorId(id);
    }

}
