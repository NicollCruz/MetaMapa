package ar.edu.utn.frba.dds.controllers;


import ar.edu.utn.frba.dds.dtos.input.agregador.*;
import ar.edu.utn.frba.dds.dtos.output.agregador.*;
import ar.edu.utn.frba.dds.services.*;
import ar.edu.utn.frba.dds.services.implementacion.NormalizadorDeHechos;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/publico")
public class AgregadorController {
    private final IAgregadorService agregadorService;
    private final ISolicitudService solicitudService;
    private final IColeccionServices coleccionServices;
    private final NormalizadorDeHechos normalizador;

    public AgregadorController(IAgregadorService agregadorService,
                               ISolicitudService solicitudService,
                               IColeccionServices coleccionServices,
                               NormalizadorDeHechos normalizador) {
        this.agregadorService = agregadorService;
        this.solicitudService = solicitudService;
        this.coleccionServices = coleccionServices;
        this.normalizador = normalizador;
    }

    // Para el frontend
    @GetMapping("/hechos")
    public Mono<ResponseEntity<PageResponseAgregadorDTO<HechoOutputDTO>>> obtenerHechos(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) Long idOrigen,
            @RequestParam(required = false) String fuenteOrigen)
    {
        Pageable pageable = PageRequest.of(page, size);

        Page<HechoOutputDTO> hechos = agregadorService.retornarHechos(idOrigen, fuenteOrigen, pageable);

        PageResponseAgregadorDTO<HechoOutputDTO> response = new PageResponseAgregadorDTO<>(
                hechos.getNumber(),
                hechos.getSize(),
                hechos.getTotalElements(),
                hechos.getTotalPages(),
                hechos.getContent()
        );
        return Mono.just(ResponseEntity.ok(response));
    }

    @GetMapping("/hechos/{id}")
    public Mono<HechoOutputDTO> obtenerHechoPorId(@PathVariable Long id)
    {
        return Mono.just(agregadorService.obtenerHechoPorId(id));
    }

    @GetMapping("/usuarios/{id_usuario}/hechos")
    public Mono<ResponseEntity<PageResponseHechoDTO>> obtenerHechosPorUsuario(
            @PathVariable("id_usuario") Long idUsuario,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<HechoOutputDTO> hechos = agregadorService.obtenerHechosPorUsuario(idUsuario, pageable);

        PageResponseHechoDTO response = new PageResponseHechoDTO(
                hechos.getNumber(),
                hechos.getSize(),
                Long.parseLong(String.valueOf(hechos.getTotalPages())),
                hechos.getTotalPages(),
                hechos.getContent()
        );

        return Mono.just(ResponseEntity.ok(response));
    }

    // Obtener todas las colecciones
    @GetMapping("/colecciones")
    public PageResponseAgregadorDTO<ColeccionDataInputDTO> obtenerColecciones(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {

        Pageable pageable = PageRequest.of(page, size);
        return coleccionServices.listarColecciones(pageable);
    }

    // Obtener una colección
    @GetMapping("/colecciones/{coleccion_handle}")
    public ResponseEntity<ColeccionDataInputDTO> obtenerColeccion(
            @PathVariable String coleccion_handle)
    {
        return ResponseEntity.ok(coleccionServices.obtenerColeccion(coleccion_handle));
    }

    // 2. Endpoint Paginado ASOCIADOS
    @GetMapping("colecciones/{coleccion_handle}/hechos-asociados")
    public ResponseEntity<PageResponseAgregadorDTO<HechoOutputDTO>> obtenerHechosAsociados(
            @PathVariable String coleccion_handle,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(coleccionServices.obtenerHechosAsociados(coleccion_handle, pageable));
    }

    // 3. Endpoint Paginado CONSENSUADOS
    @GetMapping("colecciones/{coleccion_handle}/hechos-consensuados")
    public ResponseEntity<PageResponseAgregadorDTO<HechoOutputDTO>> obtenerHechosConsensuados(
            @PathVariable String coleccion_handle,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size)  {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(coleccionServices.obtenerHechosConsensuados(coleccion_handle, pageable));
    }

    @GetMapping("/categorias")
    public Mono<List<CategoriaOutputDTO>> obtenerCategorias() {
        return Mono.just(agregadorService.listarCategorias());
    }

    /*
    // Navegación filtrada sobre una colección
    @GetMapping("/colecciones/{coleccion_handle}/hechos/criterios")
    public Mono<List<HechoOutputDTO>> obtenerHechosPorColeccionPorCriterio(@PathVariable String coleccion_handle,
                                                                @RequestBody List<CriterioInputDTO> criterios){
        List<HechoOutputDTO> hechos = coleccionServices.filtrarHechosDeColeccion(coleccion_handle, criterios);
        return Mono.just(hechos);
    }
*/

    @PostMapping("/colecciones/{coleccion_handle}/hechos")
    public List<HechoOutputDTO> obtenerHechosFiltrados(
            @PathVariable String coleccion_handle,
            @RequestBody List<CriterioInputDTO> criterios) {

        System.out.println("🔥 ENTRO AL CONTROLLER 🔥");
        System.out.println("Handle: " + coleccion_handle);
        System.out.println("Criterios: " + criterios);

        return coleccionServices.filtrarHechosDeColeccion(coleccion_handle, criterios);
    }
    /*public List<HechoOutputDTO> obtenerHechosFiltrados(@PathVariable String coleccion_handle, @RequestBody List<CriterioInputDTO> criterios) {
        return coleccionServices.filtrarHechosDeColeccion(coleccion_handle, criterios);
    }*/

    // Para la pantalla de metricas
    @GetMapping("/metricas")
    public MetricaOutputDTO obtenerMetricas(){
        return agregadorService.retornarMetricas();
    }

    // Gestión de provincias.
    @GetMapping("/provincias")
    public Mono<List<ProvinciaOutputDTO>> obtenerProvincias() {
        return Mono.just(agregadorService.obtenerProvincias());
    }

    // Gestión de ciudades
    @GetMapping("/provincias/{id}/ciudades")
    public Mono<List<CiudadOutputDTO>> obtenerCiudadesPorId(@PathVariable Long id){
        return Mono.just(agregadorService.obtenerCiudades(id));
    }


    @GetMapping("/categorias/categoriaConMasHechos")
    public String categoriaConMasHechos(){
        return agregadorService.obtenerCategoriaConMasHechos();
    }

    @GetMapping("/categorias/categoriaConMasHechos/apariciones")
    public Long cantidadDeApariciones(){
        return agregadorService.obtenerCantidadDeApariciones();
    }

    @GetMapping("/categorias/{id}/diaConMasHechos")
    public String diaConMasHechos(@PathVariable Long id){
        return agregadorService.diaConMasHechos(id);
    }

    @GetMapping("/categorias/{id}/diaConMasHechos/apariciones")
    public Long aparicionesEnEseDia(@PathVariable Long id){
        return agregadorService.cantidadHechosEnEseDia(id);
    }

    @GetMapping("/solicitudes/spam/cantidad")
    public Long cantidadDeSpam(){
        return agregadorService.cantidadDeSolicitudesSpam();
    }

    // Generar una solicitud de eliminación de un hecho
    @PostMapping("/solicitud")
    public SolicitudOutputDTO crearSolictud(@RequestBody @Valid CrearSolicitudInputDTO datos){
        SolicitudInputDTO solicitud = datos.getSolicitud();
        return solicitudService.crearSolicitud(solicitud, datos.getIdUsuario());
    }

    @GetMapping("/solicitudes/{usuario_id}")
    public List<Object[]> cantidadSolicitudes(@PathVariable Long usuario_id){
        return solicitudService.obtenerSolicitudes(usuario_id);
    }

    @GetMapping("/criterios")
    public List<NombreCriterioOutputDTO> obtenerCriterios() {
        return agregadorService.obtenerCriterios();
    }


    //---------------------------------------------------------
    @GetMapping("/municipalidades")
    public String cargarMunicipios() {
        normalizador.cargarMunicipios();
        return "Municipios cargados correctamente";
    }
}
