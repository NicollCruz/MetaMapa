package ar.edu.utn.frba.dds.controller;

import ar.edu.utn.frba.dds.entities.dtos.output.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.entities.dtos.output.HorarioOutputDTO;
import ar.edu.utn.frba.dds.entities.dtos.output.ProvinciaOutputDTO;
import ar.edu.utn.frba.dds.services.IEstadisticasService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/estadisticas")
public class EstadisticasController {
    private final IEstadisticasService EstadisticasService;

    public EstadisticasController(IEstadisticasService EstadisticasService1) {
        this.EstadisticasService = EstadisticasService1;
    }

    /*
    @GetMapping("/{coleccion_handle}/provinciaConMasHechos")
    public ProvinciaOutputDTO obtenerProvinciaPorColeccion(@PathVariable String coleccion_handle) {
        return EstadisticasService.obtenerProvinciaPorColeccion(coleccion_handle);
    }

    @GetMapping("/categorias/{idCategoria}/provinciaConMasHechos")
    public ProvinciaOutputDTO obtenerProvinciaPorCategoria(@PathVariable Long idCategoria) {
        return EstadisticasService.obtenerProvinciaPorCategoria(idCategoria);
    }

*/
    @GetMapping("/categorias/mayorCantidadDeHechos")
    public String obtenerCategoriaConMayorCantidadDeHechos() {
        return EstadisticasService.obtenerCategoriaConMasHechos();
    }

    @GetMapping("/categorias/mayorCantidadDeHechos/cantidadApariciones")
    public long obtenerAparicionesDeCategoriaConMayorCantidadDeHechos() {
        return EstadisticasService.obtenerCantidadDeApariciones();
    }

    @GetMapping("/categorias/{idCategoria}/diaConMasHechos")
    public String obtenerHorarioPorCategoria(@PathVariable Long idCategoria) {
        return EstadisticasService.diaConMasHechos(idCategoria);
    }

    @GetMapping("/categorias/{idCategoria}/diaConMasHechos/cantidadHechos")
    public long obtenerCantidadDeHechosEnEseDia(@PathVariable Long idCategoria) {
        return EstadisticasService.cantidadHechosEnEseDia(idCategoria);
    }

    @GetMapping("/solicitudes/cantidadDeSpam")
    public long cantidadDeSpam(){
        return EstadisticasService.cantidadDeSolicitudesSpam();
    }

    @GetMapping("/categorias/archivoCSV")
    public byte[] obtenerCategoriasCSV(){
        return EstadisticasService.obtenerCSVDeCategorias();
    }

    @GetMapping("/colleciones/archivoCSV")
    public byte[] obtenerColleccionesCSV(){
        return EstadisticasService.obtenerCSVDeColecciones();
    }

}
