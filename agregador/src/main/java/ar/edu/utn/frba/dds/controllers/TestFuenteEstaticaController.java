package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.dtos.input.agregador.PageResponseDTO;
import ar.edu.utn.frba.dds.dtos.input.fuenteEstatica.ArchivoCSVInputDTO;
import ar.edu.utn.frba.dds.dtos.output.fuenteEstatica.ArchivoCSVOutputDTO;
import ar.edu.utn.frba.dds.services.implementacion.clientes.ClienteFuenteEstatica;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/test/estatica")
public class TestFuenteEstaticaController {

    private final ClienteFuenteEstatica cliente;

    public TestFuenteEstaticaController(ClienteFuenteEstatica cliente) {
        this.cliente = cliente;
    }

    @GetMapping("/hechos")
    public Mono<PageResponseDTO> obtenerHechos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
         return cliente.obtenerPaginaHechos(page, size);
    }

//    @GetMapping("/hechos/todos")
//    public Mono<List<HechoFuenteInputDTO>> obtenerTodosLosHechos(){
//        return cliente.obtenerTodosLosHechos();
//    }

    @GetMapping("/csv/hechos/{id}")
    public Mono<PageResponseDTO> obtenerHechosPorCSV(@PathVariable Long id,
                                                    @RequestParam(defaultValue = "0") @Min(0)int page,
                                                    @RequestParam(defaultValue = "10") @Min(1) @Max(15000) int size) {
        return cliente.obtenerHechosPorCSV(id,page,size);
    }

    @GetMapping("/csv")
    public Mono<ResponseEntity<List<ArchivoCSVOutputDTO>>> obtenerArchivosCSV() {
        return cliente.obtenerArchivosCSV()
                .map(ResponseEntity::ok);
    }

    @GetMapping("/csv/{id}")
    public Mono<ResponseEntity<ArchivoCSVOutputDTO>> obtenerArchivoCSV(@PathVariable Long id) {
        return cliente.obtenerArchivoCSV(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/csv")
    public Mono<ResponseEntity<ArchivoCSVOutputDTO>> agregarArchivoCSV(@RequestBody ArchivoCSVInputDTO nuevoCSV) {
        return cliente.agregarArchivoCSV(nuevoCSV)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/csv/{id}")
    public Mono<ResponseEntity<Void>> eliminarArchivoCSV(@PathVariable Long id) {
        return cliente.eliminarArchivoCSV(id)
                .thenReturn(ResponseEntity.noContent().build());
    }
}