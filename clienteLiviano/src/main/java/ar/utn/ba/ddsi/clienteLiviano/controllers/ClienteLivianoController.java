package ar.utn.ba.ddsi.clienteLiviano.controllers;

import ar.utn.ba.ddsi.clienteLiviano.dto.EstadoHecho;
import ar.utn.ba.ddsi.clienteLiviano.dto.FormularioCreacionDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.UsuarioDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.*;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.georef.ProvinciaInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.output.*;
import ar.utn.ba.ddsi.clienteLiviano.exceptionHandler.NotFoundException;
import ar.utn.ba.ddsi.clienteLiviano.exceptionHandler.ServiceException;
import ar.utn.ba.ddsi.clienteLiviano.exceptionHandler.SpamValidationException;
import ar.utn.ba.ddsi.clienteLiviano.services.IClienteLivianoDinamicaService;
import ar.utn.ba.ddsi.clienteLiviano.services.IClienteLivianoProxyService;
import ar.utn.ba.ddsi.clienteLiviano.services.IClienteLivianoService;
import ar.utn.ba.ddsi.clienteLiviano.services.IClienteLivianoEstaticaService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.View;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Controller
public class ClienteLivianoController {

    private final IClienteLivianoService clienteLivianoService;
    private final IClienteLivianoDinamicaService clienteLivianoDinamicaService;
    private final IClienteLivianoEstaticaService clienteLivianoEstaticaService;
    private final IClienteLivianoProxyService clienteLivianoProxyService;
    private final View error;
    private final HttpSession httpSession;
    @Value("${app.upload.dir}")
    private String uploadDir;

    public ClienteLivianoController(IClienteLivianoService clienteLivianoService,
                                    IClienteLivianoDinamicaService clienteLivianoDinamicaService,
                                    IClienteLivianoEstaticaService clienteLivianoEstaticaService,
                                    IClienteLivianoProxyService clienteLivianoProxyService,
                                    View error, HttpSession httpSession) {
        this.clienteLivianoService = clienteLivianoService;
        this.clienteLivianoDinamicaService = clienteLivianoDinamicaService;
        this.clienteLivianoEstaticaService = clienteLivianoEstaticaService;
        this.clienteLivianoProxyService = clienteLivianoProxyService;
        this.error = error;
        this.httpSession = httpSession;
    }

    @GetMapping("/colecciones")
    public String mostrarColecciones( @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "9") int size,
                                      Model model,
                                      @ModelAttribute UsuarioDTO usuario) {
        try {
            PageResponseInputDTO<ColeccionDataInputDTO> colecciones = clienteLivianoService.obtenerColecciones(page, size);

            List<Integer> numeroDePaginas = obtenerNumerosPagina(colecciones.getTotalPages(), page);


            model.addAttribute("pageNumbers", numeroDePaginas);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", colecciones.getTotalPages());
            model.addAttribute("totalItems", colecciones.getTotalElements());

            model.addAttribute("colecciones", colecciones.getHechos());
            return "colecciones";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("contenido", "error-conexion");
            return "error-conexion"; //HTML con error: no se pudieron traer las colecciones
        }
    }


    @GetMapping("/colecciones/{coleccion_handle}")
    public String mostrarHechosPorColeccion(@PathVariable String coleccion_handle,
                                            @RequestParam(required = false, defaultValue = "false") Boolean curado,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "9") int size,
                                            Model model) {
        try {
            ColeccionDataInputDTO coleccion = clienteLivianoService.obtenerColeccion(coleccion_handle);

            PageResponseInputDTO<HechoInputDTO> paginaHechos;

            if (Boolean.TRUE.equals(curado)) {
                paginaHechos = clienteLivianoService.obtenerHechosConsensuados(coleccion_handle, page, size);
            } else {
                paginaHechos = clienteLivianoService.obtenerHechosAsociados(coleccion_handle, page, size);
            }

            List<NombreCriterioDTO> criterios = clienteLivianoService.obtenerCriterios();

            List<CategoriaInputDTO> categorias = clienteLivianoService.obtenerCategorias();

            ObjectMapper mapper = new ObjectMapper();

            model.addAttribute("criteriosJson", mapper.writeValueAsString(criterios));
            model.addAttribute("categoriasJson", mapper.writeValueAsString(categorias));

            model.addAttribute("categorias", categorias);

            model.addAttribute("criterios", criterios);

            model.addAttribute("coleccion", coleccion);

            model.addAttribute("hechos", paginaHechos.getHechos());

            model.addAttribute("esCurado", curado);
            model.addAttribute("contenido", "hechos");

            List<Integer> numeroDePaginas = obtenerNumerosPagina(paginaHechos.getTotalPages(), page);
            model.addAttribute("pageNumbers", numeroDePaginas);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", paginaHechos.getTotalPages());
            model.addAttribute("totalItems", paginaHechos.getTotalElements());

            return "hechos";
        } catch (NotFoundException | ServiceException e) {
            model.addAttribute("error", e.getMessage());
            return "error-conexion";
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }


    @PostMapping(
            value = "/colecciones/{coleccion_handle}/filtrar",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseBody
    public List<HechoInputDTO> obtenerHechosFiltrados(@PathVariable String coleccion_handle,
                                                      @RequestBody List<CriterioInputDTO> criterios){

        return clienteLivianoService.obtenerHechosFiltrados(coleccion_handle, criterios);

    }

    private List<Integer> obtenerNumerosPagina(long paginasTotales, int page) {
        int totalPages = (int) paginasTotales;
        int radio = 2;
        int startPage = Math.max(0, page - radio);
        int endPage = Math.min(totalPages - 1, page + radio);

        if (endPage - startPage < 2 * radio) {
            if (startPage == 0) {
                endPage = Math.min(totalPages - 1, startPage + (2 * radio));
            } else if (endPage == totalPages - 1) {
                startPage = Math.max(0, endPage - (2 * radio));
            }
        }

        return IntStream.rangeClosed(startPage, endPage)
                .boxed()
                .toList();
    }

    @GetMapping("/hechos/{id}") // Punto 9
    public String mostrarHecho(@PathVariable Long id, Model model) {
        try {
            HechoInputDTO hecho = clienteLivianoService.obtenerHecho(id);
            CrearSolicitudOutputDTO formularioDto = new CrearSolicitudOutputDTO(new SolicitudOutputDTO(), null);
            model.addAttribute("hecho", hecho);
            model.addAttribute("formularioDto", formularioDto);
            return "ver-hecho"; //HTML del display del hecho con sus atributos
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "error-conexion";
        }
    }

    @PostMapping("/hechos/{id}/solicitudes")
    public String generarSolicitud(@PathVariable Long id,
                                   @Valid @ModelAttribute CrearSolicitudOutputDTO formularioDto, // Recibimos el objeto padre
                                   BindingResult bindingResult,
                                   RedirectAttributes redirectAttributes,
                                   HttpSession httpSession) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("mensajeError", "Datos inválidos en la solicitud.");
            return "redirect:/hechos/{id}";
        }
        if (formularioDto.getSolicitud().getDescripcion().length() < 500) {
            redirectAttributes.addFlashAttribute("mensajeError", "Su solicitud debe tener al menos 500 palabras de justificación.");
            return "redirect:/hechos/{id}";
        }
        formularioDto.getSolicitud().setIdentificadorHecho(id);
        formularioDto.setIdUsuario(gestionarId(httpSession));
        try {
            clienteLivianoService.crearSolicitud(formularioDto);
        } catch (SpamValidationException s) {
            redirectAttributes.addFlashAttribute("mensajeError", "Su solicitud ha sido rechazada por ser considerada spam. Intentalo otra vez.");
            return "redirect:/hechos/{id}";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError", "Ha ocurrido un error. Intentalo más tarde, por favor.");
            return "redirect:/hechos/{id}";
        }
        redirectAttributes.addFlashAttribute("mensajeExito", "Tu solicitud ha sido envíada. En breve será revisada por un administrador.");
        return "redirect:/hechos/{id}";
    }

    @GetMapping("/panel")
    public String mostrarPanelContribuyente(Model model, HttpSession session,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        //Obtener id del usuario desde la sesión
        Object idUsuarioObj = session.getAttribute("idUsuario");
        if (idUsuarioObj == null) {
            return "redirect:/login"; // si no está logueado, redirigimos
        }
        Long idUsuario = Long.valueOf(idUsuarioObj.toString());

        String token = gestionarToken(httpSession);

        //Hechos del usuario
        PageResponseInputDTO<HechoInputDTO> response = clienteLivianoService.mostrarHechosDeUsuario(idUsuario, page, size, token);

        // Calcular estadísticas por estado
        long aprobados = response.getHechos().stream()
                .filter(h -> h.getEstado() == EstadoHecho.APROBADO)
                .count();

        long pendientes = response.getHechos().stream()
                .filter(h -> h.getEstado() == EstadoHecho.PENDIENTE)
                .count();

        long rechazados = response.getHechos().stream()
                .filter(h -> h.getEstado() == EstadoHecho.RECHAZADO)
                .count();

        List<Integer> dataSolicitudes = clienteLivianoService.obtenerSolicitudesDeCliente(idUsuario);

        model.addAttribute("solicitudes", dataSolicitudes);
        model.addAttribute("hechos", response.getHechos());
        model.addAttribute("stats", Map.of(
                "aprobados", aprobados,
                "pendientes", pendientes,
                "rechazados", rechazados
        ));
        model.addAttribute("page", response.getPage());
        model.addAttribute("size", response.getSize());
        model.addAttribute("totalPages", response.getTotalPages());
        model.addAttribute("totalElements", response.getTotalElements());

        //Devolver vista
        return "panel-contribuyente";
    }


    @GetMapping("/hechos/buscar-detalle")
    public String buscarYRedireccionar(@RequestParam Long idOrigen,
                                       @RequestParam(defaultValue = "DINAMICA") String fuenteOrigen,
                                       RedirectAttributes redirectAttributes,
                                       Model model) {
        try {
            // 1. Llamamos al servicio para preguntar "¿Cuál es el ID de Agregador para este hecho?"
            PageResponseInputDTO<HechoInputDTO> response = clienteLivianoService.obtenerHechoConOrigen(idOrigen, fuenteOrigen);

            String idAgregador = response.getHechos().get(0).getIdHecho();

            if (idAgregador != null) {
                return "redirect:/hechos/" + idAgregador;
            } else {
                redirectAttributes.addFlashAttribute("mensajeError", "Ha ocurrido un error inesperado.");
                return "redirect:/panel";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeInfo", "El hecho se encuentra sincronizándose. Intenta más tarde.");
            return "redirect:/panel";
        }
    }


    @GetMapping("/hechos/{id}/modificar")
    public String modificarHecho(@PathVariable Long id,
                                 Model model,
                                 RedirectAttributes redirectAttributes,
                                 HttpSession httpSession) {
        try {
            HechoInputDTO hecho = clienteLivianoDinamicaService.obtenerHecho(id);

            if (!Objects.equals(gestionarId(httpSession), hecho.getIdUsuario())) {
                return "redirect:/";
            }

            model.addAttribute("hecho", hecho);

            List<CategoriaInputDTO> categorias = clienteLivianoService.obtenerCategorias();

            model.addAttribute("categorias", categorias);

            List<ProvinciaInputDTO> provincias = clienteLivianoService.obtenerProvincias();

            model.addAttribute("provincias", provincias);

            ModificacionFormularioDTO formulario = new ModificacionFormularioDTO();

            cargarDatosAFormulario(formulario, hecho, categorias, provincias);

            model.addAttribute("formulario", formulario);

            return "modificacion-hecho";
        } catch (Exception e) {
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "En estos momentos el hecho no ha podido ser cargado. Intentalo más tarde. " + e.getMessage());
            return "redirect:/panel";
        }
    }

    @PostMapping("/hechos/{id}/modificar")
    public String modificarHecho(@PathVariable Long id,
                                 Model model,
                                 RedirectAttributes redirectAttributes,
                                 @Valid @ModelAttribute("formulario") ModificacionFormularioDTO formulario,
                                 BindingResult bindingResult,
                                 @RequestParam("archivo") MultipartFile archivo,
                                 HttpSession httpSession) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categorias", clienteLivianoService.obtenerCategorias());
            model.addAttribute("provincias", clienteLivianoService.obtenerProvincias());
            HechoInputDTO hecho = clienteLivianoDinamicaService.obtenerHecho(id);

            model.addAttribute("hecho", hecho);
            return "modificacion-hecho";
        }

        Path rutaArchivoFisico = null;

        try {
            if (!archivo.isEmpty()) {
                String nombreUnico = UUID.randomUUID().toString() + "_" +
                        Paths.get(archivo.getOriginalFilename()).getFileName().toString();

                Path rutaUploads = Paths.get(uploadDir);
                if (!Files.exists(rutaUploads)) {
                    Files.createDirectories(rutaUploads);
                }

                rutaArchivoFisico = rutaUploads.resolve(nombreUnico);

                Files.copy(archivo.getInputStream(), rutaUploads.resolve(nombreUnico), StandardCopyOption.REPLACE_EXISTING);

                formulario.setNuevoPathMultimedia(nombreUnico);

                String tipo = archivo.getContentType();
                if (tipo != null) {
                    if (tipo.startsWith("image")) formulario.setNuevoTipoMultimedia("IMAGEN");
                    else if (tipo.startsWith("video")) formulario.setNuevoTipoMultimedia("VIDEO");
                    else formulario.setNuevoTipoMultimedia("desconocido");
                }
            }
            formulario.setUsuarioId(gestionarId(httpSession));

            if( Objects.equals(formulario.getNuevaCategoriaId(), formulario.getViejaCategoriaId()))
            {
                formulario.setNuevaCategoriaId(null);
            }
            String token = gestionarToken(httpSession);
            try {
                clienteLivianoDinamicaService.modificarHecho(id, formulario, token);
            } catch (Exception e) {
                if ( rutaArchivoFisico != null ) {
                    Files.deleteIfExists(rutaArchivoFisico);
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
            HechoInputDTO hecho = clienteLivianoDinamicaService.obtenerHecho(id);
            model.addAttribute("hecho", hecho);
            model.addAttribute("categorias", clienteLivianoService.obtenerCategorias());
            model.addAttribute("provincias", clienteLivianoService.obtenerProvincias());
            model.addAttribute("mensajeError", "Ha ocurrido un error. Intentalo más tarde, por favor.");
            return "modificacion-hecho";
        }
        redirectAttributes.addFlashAttribute("mensajeExito", "Su solicitud de modificación de hecho ha sido creado correctamente. ¡Espera a que un administrador lo apruebe para que puedas visualizarlo!");
        return "redirect:/panel";
    }

    private void cargarDatosAFormulario(ModificacionFormularioDTO formulario, HechoInputDTO hecho,
                                        List<CategoriaInputDTO> categorias, List<ProvinciaInputDTO> provincias) {
        formulario.setNuevoTitulo(hecho.getTitulo());
        formulario.setNuevaDescripcion(hecho.getDescripcion());

        Long categoriaId = categorias.stream().filter(c -> Objects.equals(c.getNombreCategoria(), hecho.getCategoria())).findFirst().orElseThrow().getId();
        formulario.setNuevaCategoriaId(categoriaId);
        formulario.setViejaCategoriaId(categoriaId);


        Long provinciaId = provincias.stream().filter(c -> Objects.equals(c.getNombre(), hecho.getNombreProvincia())).findFirst().orElseThrow().getId();
        formulario.setNuevaProvinciaId(provinciaId);
        formulario.setViejaProvinciaId(provinciaId);

        formulario.setNuevaLatitud(hecho.getLatitud());
        formulario.setNuevaLongitud(hecho.getLongitud());
    }

    @GetMapping("/mapa")
    public String mostrarMapaInteractivo(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "9") int size,
                                         Model model) {  //se hace on JS
        try {
            //List<HechoInputDTO> hechos = clienteLivianoService.obtenerTodosLosHechos();
            //model.addAttribute("hechos", hechos);
            PageResponseInputDTO<ColeccionDataInputDTO> colecciones = clienteLivianoService.obtenerColecciones(page, size);
            model.addAttribute("colecciones", colecciones.getHechos());
            return "pruebamapa"; //Mapa interactivo
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "index";
        }
    }


    @GetMapping("/perfil")
    public String pantallaPefil(Model model) {
        return "construccion";
    }

    @GetMapping("/mapaHecho")
    @ResponseBody
    public PageResponseInputDTO<HechoInputDTO> mostrarMapaHechos(@RequestParam(defaultValue = "0") int page,
                                                                 @RequestParam(defaultValue = "10") int size) {  //se hace on JS
        return clienteLivianoService.obtenerTodosLosHechos(page, size);
    }

    @PostMapping("/contribuir")
    public String guardarHecho(
            @Valid @ModelAttribute("formulario") FormularioCreacionDTO formulario,
            BindingResult bindingResult, //NOTE: permite capturar errores de validación
            @RequestParam("archivo") MultipartFile archivo,
            Model model,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categorias", clienteLivianoService.obtenerCategorias());
            model.addAttribute("provincias", clienteLivianoService.obtenerProvincias());
            return "contribuir";
        }


        Path rutaArchivoFisico = null;
        try {
            if (!archivo.isEmpty()) {
                String nombreUnico = UUID.randomUUID().toString() + "_" +
                        Paths.get(archivo.getOriginalFilename()).getFileName().toString();

                Path rutaUploads = Paths.get(uploadDir);
                if (!Files.exists(rutaUploads)) {
                    Files.createDirectories(rutaUploads);
                }

                rutaArchivoFisico = rutaUploads.resolve(nombreUnico);

                Files.copy(archivo.getInputStream(), rutaUploads.resolve(nombreUnico), StandardCopyOption.REPLACE_EXISTING);

                formulario.setContenido_multimedia(nombreUnico);

                String tipo = archivo.getContentType();
                if (tipo != null) {
                    if (tipo.startsWith("image")) formulario.setTipo_multimedia("IMAGEN");
                    else if (tipo.startsWith("video")) formulario.setTipo_multimedia("VIDEO");
                    else formulario.setTipo_multimedia("desconocido");
                }
            }
            formulario.setIdUsuario(gestionarId(session));
            try {
                clienteLivianoDinamicaService.crearHecho(formulario);
            } catch (Exception e) {
                if( rutaArchivoFisico != null )
                {
                    Files.deleteIfExists(rutaArchivoFisico);
                }
                throw e;
            }
        } catch (Exception e) {
            model.addAttribute("categorias", clienteLivianoService.obtenerCategorias());
            model.addAttribute("provincias", clienteLivianoService.obtenerProvincias());
            model.addAttribute("mensajeError", "Ha ocurrido un error. Intentalo más tarde, por favor.");
            return "contribuir";
        }
        redirectAttributes.addFlashAttribute("mensajeExito", "El hecho ha sido creado correctamente. ¡Espera a que un administrador lo apruebe para que puedas visualizarlo!");
        return "redirect:/";
    }

/*
    @GetMapping("/colecciones/{coleccion_handle}/filtrar")
    public String obtenerColeccionesFiltradas(Model model,
                                              @PathVariable String coleccion_handle,
                                              @ModelAttribute UsuarioDTO usuario, //TODO: deberia ser con ID (en todos los usuarioDTO)
                                              @RequestParam List<String> filtros) {
        try {
            //model.addAttribute("filtros", filtros); quizas lo quiere el HTML
            List<HechoInputDTO> Hechos = clienteLivianoService.obtenerHechosFiltrados(coleccion_handle, filtros);
            model.addAttribute("Hechos", Hechos);
            return "colecciones"; //HTML de listar colecciones
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "colecciones"; //errores por no existir algun filtro, etc
        }

    }
*/
    //-----------------------------panel admin------------------------------------------

    @GetMapping("/admin")
    public String mostrarPanelAdministrativo(Model model) {
        try {
            MetricasInputDTO metrica = clienteLivianoService.obtenerMetricas();
            model.addAttribute("cantidadUsuarios", metrica.cantidadDeUsuarios);
            model.addAttribute("cantidadHechos", metrica.cantidadDeHechos);
            model.addAttribute("cantidadHechosPendientes", metrica.cantidadDeHechosPendientesAprobacion);
            model.addAttribute("cantidadColecciones", metrica.cantidadDeColecciones);
            model.addAttribute("cantidadSolicitudesEliminacion", metrica.cantidadDeSolicitudesDeEliminacion);
            return "admin";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "error-conexion";
        }
    }
    //------------- PANEL MODERACIÓN -----------------------------------------------
    @GetMapping("/admin/moderacion")
    public String mostrarHechosValidar(Model model, HttpSession session) {
        try {
            Long usuarioId = null;
            Object idUsuarioObj = session.getAttribute("idUsuario");

            if (idUsuarioObj != null) {
                try {
                    usuarioId = Long.valueOf(idUsuarioObj.toString());
                } catch (NumberFormatException e) {
                    System.out.println("Advertencia: 'idUsuario' en sesión no es un Long válido.");
                }
            }

            String token = gestionarToken(session);

            List<HechoInputDTO> hechosNuevos = clienteLivianoDinamicaService.mostrarHechosNuevos(token);

            List<SolicitudInputDTO> solicitudesEliminacion = clienteLivianoService.mostrarSolicitudes(token);

            List<ModificacionListInputDTO> hechosModificado = clienteLivianoDinamicaService.obtenerHechosModificados(token);

//            for (ModificacionListInputDTO modificacion : hechosModificado) {
//                System.out.println("Hecho:" + modificacion);
//            }

            model.addAttribute("hechosPendientes", hechosNuevos);
            model.addAttribute("solicitudesEliminacion", solicitudesEliminacion);
            model.addAttribute("hechosModificado", hechosModificado);

            return "panel/moderacion";
        } catch (Exception e) {
            model.addAttribute("mensajeError", "Ha ocurrido un error. Intentalo más tarde, por favor." + e.getMessage());
            return "error-conexion";
        }
    }
    //----- para aceptar un hecho pendiente de aprobación
    @PatchMapping("/admin/moderacion/hechos/{id}/aceptacion")
    @ResponseBody // Necesario para devolver JSON y no una vista
    public ResponseEntity<?> cambiarEstadoHecho(@PathVariable Long id,
                                                @Valid @RequestBody AceptacionHechoInputDTO aceptacionHechoInputDTO,
                                                HttpSession httpSession) {
        try {
            String token  = gestionarToken(httpSession);
            aceptacionHechoInputDTO.setAdministradorId(gestionarId(httpSession));
            Boolean resultado = clienteLivianoDinamicaService.aceptarHecho(id, aceptacionHechoInputDTO, token);
            return ResponseEntity.ok(resultado);
        } catch (Exception e) {
            System.out.println("Error al cambiar estado del hecho ID " + id + ": " + e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of("mensaje", "Error interno al procesar la solicitud: " + e.getMessage()));
        }
    }
    //------------- para aprobar una solicitud de eliminación
    @PatchMapping("/admin/solicitud/{idSolicitud}")
    @ResponseBody
    public ResponseEntity<?> cambiarEstadoSolicitudes(@PathVariable Long idSolicitud,
                                                      @Valid @RequestBody ActualizarEstadoSolicitudOutputDTO actualEstadoSolicitudOutputDTO,
                                                      HttpSession httpSession) {
        try {
            String token = gestionarToken(httpSession);
            actualEstadoSolicitudOutputDTO.setAdministradorId(gestionarId(httpSession));
            System.out.println("EN CONTROLLER:" + actualEstadoSolicitudOutputDTO);
            Boolean resultado = clienteLivianoService.aceptarCambioSolicitud(idSolicitud, actualEstadoSolicitudOutputDTO, token);
            return ResponseEntity.ok(resultado);

        } catch (Exception e) {
            System.out.println("ERROR EN CONTROLLER:" + actualEstadoSolicitudOutputDTO);
            System.err.println("Error al cambiar estado del hecho ID " + idSolicitud + ": " + e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of("mensaje", "Error interno al procesar la solicitud: " + e.getMessage()));
        }
    }

    @GetMapping("/admin/detalle/{modificacionId}")
    public ResponseEntity<Object> obtenerDetalleComparacion(@PathVariable Long modificacionId, HttpSession session) {
        try {
            String token = gestionarToken(session);
            ModificacionDetalleInputDTO dto = clienteLivianoDinamicaService.obtenerDetalleComparacion(modificacionId, token);
            System.out.println("Detalle de hecho modificacion: " + dto);
            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("mensaje", "Error al traer el detalle del hecho modificado: " + e.getMessage()));

        }
    }

    @PutMapping("/admin/modificacion/{modificacionId}")
    public ResponseEntity<Object> procesarModificacion(
            @PathVariable Long modificacionId,
            @RequestBody DevolucionModificacionInputDTO devolucionModificacion,
            HttpSession httpSession) {
        try {
            devolucionModificacion.setAdministradorId(gestionarId(httpSession));
            String token = gestionarToken(httpSession);
            clienteLivianoDinamicaService.procesarModificacion(modificacionId, devolucionModificacion, token);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.internalServerError().body(Map.of("mensaje", "Error al devolver modificacion: " + e.getMessage()));
        }
    }

    //--------------------- PANEL COLECCIONES ------------------------------------
    @GetMapping("/admin/colecciones")
    public String mostrarColecciones( @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      Model model) {
        try {

            PageResponseInputDTO<ColeccionDTO> response = clienteLivianoService.obtenerColeccionesDatos(page, size);
            List<ColeccionDTO> colecciones = response.getHechos();
            colecciones.forEach(c -> {
                System.out.println("Colección: " + c.getTitulo() +
                        //" | Fuente: " + c.getFuenteNueva() +
                        " | Algoritmo: " + c.getAlgoritmoDeConsenso()+
                        "|fuente nombre:" + c.getFuentes());
            });

            List<FuenteInputDTO> fuentes = clienteLivianoService.obtenerFuentesDisponibles();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, String> criteriosMap = new HashMap<>();
            for (ColeccionDTO coleccionDTO : colecciones) {
                criteriosMap.put(coleccionDTO.getHandle(), mapper.writeValueAsString(coleccionDTO.getCriterios()));
            }
            model.addAttribute("criteriosJson", criteriosMap);
            model.addAttribute("colecciones", colecciones);
            model.addAttribute("todasLasFuentes",fuentes);

            List<Integer> numeroDePaginas = obtenerNumerosPagina(response.getTotalPages(), page);


            model.addAttribute("pageNumbers", numeroDePaginas);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", response.getTotalPages());
            model.addAttribute("totalItems", response.getTotalElements());


            return "panel/coleccionesAdmin";
        } catch (Exception e) {
            model.addAttribute("mensajeError", "Error al cargar colecciones: " + e.getMessage());
            return "error-conexion";
        }
    }
    @GetMapping("/admin/fuetes")
    public List<FuenteInputDTO> listarFuentes(){
        return  clienteLivianoService.obtenerFuentesDisponibles();
    }

    @PostMapping("/admin/colecciones")
    public String crearColeccion(@Valid @ModelAttribute ColeccionInputDTO dto,
                                 HttpSession httpSession,
                                 RedirectAttributes redirectAttributes) {
        System.out.println("Entró al controller de crearColeccion");
        System.out.println("DTO recibido: " + dto);
        System.out.println("Criterios: " + dto.getCriterios());

        try{
            dto.setIdAdmin(gestionarId(httpSession));

            String tokenHeader = gestionarToken(httpSession);

            mapearFuentesIdADTO(dto);

            clienteLivianoService.crearColeccion(dto, tokenHeader);

            redirectAttributes.addFlashAttribute("mensajeExito", "La colección ha sido creada exitosamente.");

            return "redirect:/admin/colecciones";
        } catch(Exception e){
            System.err.println("Error en crearColeccion:");
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("mensajeError", "Ha ocurrido un error al crear la colección. Por favor, inténtalo más tarde.");
            return "redirect:/admin/colecciones";
        }
    }

    private void mapearFuentesIdADTO(ColeccionInputDTO dto) {
        if (dto.getIdsFuentesAsociadas() != null && !dto.getIdsFuentesAsociadas().isEmpty()) {
            List<FuenteInputDTO> toAdd = new ArrayList<>();
            List<FuenteInputDTO> listaFuentes = clienteLivianoService.obtenerFuentesDisponibles();
            for (Long idFuente : dto.getIdsFuentesAsociadas()) {
                FuenteInputDTO fuenteDto = listaFuentes.stream().filter( f -> f.getId() == idFuente ).findFirst().get();
                toAdd.add(fuenteDto);
            }
            dto.setFuentes(toAdd);
        }

    }

    //@PutMapping(value = "/admin/colecciones/{handle}", params = "_method=put")
    @PutMapping("/admin/colecciones/{handle}")
    public String editarColeccionDesdeFormulario(@PathVariable String handle,
                                                 @ModelAttribute ColeccionInputDTO dto,
                                                 HttpSession session,
                                                 Model model,
                                                 RedirectAttributes redirectAttributes) {
        try {
            dto.setIdAdmin(gestionarId(session));

            // 2. RECUPERAMOS EL TOKEN
            String tokenRaw = (String) session.getAttribute("accessToken"); // <--- La key exacta

            // 3. FORMATEAMOS EL TOKEN (El estándar es "Bearer " + token)
            String tokenHeader = "Bearer " + tokenRaw;

            mapearFuentesIdADTO(dto);

            ColeccionDTO coleccionEditada = clienteLivianoService.editarColeccion(handle,dto, tokenHeader);
            redirectAttributes.addFlashAttribute("mensajeExito", "La colección ha sido editada exitosamente.");
            return "redirect:/admin/colecciones";
        } catch (Exception e) {

            model.addAttribute("mensajeError", "Error al editar colección: " + e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "Ha ocurrido un error al editar la colección. Por favor, inténtalo más tarde.");

            return "redirect:/admin/colecciones";
        }
    }

    @DeleteMapping("/admin/colecciones/{handle}")
    public String eliminarColeccion(@PathVariable String handle,
                                    HttpSession session,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        try {

            System.out.println("Entré al endpoint de eliminar coleccion");
            System.out.println(handle);
            clienteLivianoService.eliminarColeccion(handle);
            System.out.println("Terminé");
            redirectAttributes.addFlashAttribute("mensajeExito", "La colección se ha eliminado correctamente.");
        } catch (Exception e) {
            System.out.println("Fallé");
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "La colección no ha podido ser eliminada. Intentalo más tarde.");
        }
        return "redirect:/admin/colecciones";
    }

    @GetMapping("/admin/criterios")
    @ResponseBody
    public List<NombreCriterioDTO> listarCriterios() {
        return clienteLivianoService.obtenerCriterios();
    }


// *-------------------- PANEL DE CONFIGURACIÓN ----------------------
@GetMapping("/admin/configuracion")
public String obtenerPanelConfiguracion(Model model,
                                        HttpSession httpSession) { // Saqué RedirectAttributes, ver nota abajo*

    List<ArchivoCSVInputDTO> csv = new ArrayList<>();
    List<FuenteProxyInputDTO> fuentesProxy = new ArrayList<>();
    FuenteUsadaInputDTO fuenteUsada = null;
    FuenteCreacionOutputDTO creacionFuente = new FuenteCreacionOutputDTO();
    ConfigurarFuenteOutputDTO configurarFuenteOutputDTO = new ConfigurarFuenteOutputDTO();
    try {
        String token = gestionarToken(httpSession);
        csv = clienteLivianoEstaticaService.obtenerCSV(token);
        fuentesProxy = clienteLivianoProxyService.obtenerFuentes(token);
        fuenteUsada = clienteLivianoProxyService.obtenerFuenteUsada(token);
    } catch( Exception e ) {
        System.out.println("Error al cargar configuración: " + e.getMessage());
        model.addAttribute("mensajeError", "Error cargando datos: " + e.getMessage());
    }
    model.addAttribute("csv", csv);
    model.addAttribute("fuentesProxy", fuentesProxy);
    model.addAttribute("fuenteUsada", fuenteUsada);
    model.addAttribute("creacionFuente", creacionFuente);
    model.addAttribute("configurarFuente", configurarFuenteOutputDTO);

    return "panel/configuracion";
}

    // --- EL POST MAPPING NUEVO ---
    @PostMapping("/admin/importar-csv")
    public String importarCSV(@RequestParam("file") MultipartFile file,
                              RedirectAttributes redirectAttributes,
                              HttpSession httpSession) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("mensajeError", "Por favor selecciona un archivo para subir.");
            return "redirect:/admin/configuracion";
        }

        String nombreArchivo = file.getOriginalFilename();

        if (nombreArchivo == null || !nombreArchivo.toLowerCase().endsWith(".csv")) {
            redirectAttributes.addFlashAttribute("mensajeError", "El archivo debe tener extensión .csv");
            return "redirect:/admin/configuracion";
        }

        String token = gestionarToken(httpSession);

        try {
            Path directorioImagenes = Paths.get("csv");
            if (!Files.exists(directorioImagenes)) {
                Files.createDirectories(directorioImagenes);
            }
            Path rutaCompleta = directorioImagenes.resolve(nombreArchivo);

            Files.copy(file.getInputStream(), rutaCompleta, StandardCopyOption.REPLACE_EXISTING);

            ArchivoCSVCreacionOutputDTO inputDTO = new ArchivoCSVCreacionOutputDTO();
            inputDTO.setNombreCSV(nombreArchivo);
            inputDTO.setRutaCSV(rutaCompleta.toString());

            try {
                clienteLivianoEstaticaService.guardarCSV(inputDTO, token);
            }  catch (Exception e) {
                Files.deleteIfExists(rutaCompleta);
                throw e;
            }
            redirectAttributes.addFlashAttribute("mensajeExito", "Archivo CSV importado correctamente: " + nombreArchivo);
        } catch (IOException e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("mensajeError", "Error al guardar el archivo en el servidor " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("mensajeError", "Error al procesar la fuente estática: " + e.getMessage());
        }
        return "redirect:/admin/configuracion";
    }

    @PostMapping("/admin/nueva-fuente")
    public String crearNuevaFuente(@ModelAttribute("creacionFuente") FuenteCreacionOutputDTO fuenteCreacionOutputDTO,
                                   RedirectAttributes redirectAttributes,
                                   HttpSession httpSession) {

        try {
            String token = gestionarToken(httpSession);
            clienteLivianoProxyService.agregarFuente(fuenteCreacionOutputDTO, token);
            redirectAttributes.addFlashAttribute("mensajeExito", "Fuente agregada correctamente.");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes
                    .addFlashAttribute("mensajeError", "Ha ocurrido un error al intentar crear la fuente. Por favor, intentalo más tarde. " + e.getMessage());
        }
        return "redirect:/admin/configuracion";
    }

    @PostMapping("/admin/configurar-fuente")
    public String configurarFuente(@ModelAttribute("configurarFuente") ConfigurarFuenteOutputDTO configurarFuenteOutputDTO,
                                   RedirectAttributes redirectAttributes,
                                   HttpSession httpSession) {
        System.out.println("La fuente a configurar es: " + configurarFuenteOutputDTO);
        try {
            String token = gestionarToken(httpSession);
            clienteLivianoProxyService.configurarFuente(configurarFuenteOutputDTO, token);
            redirectAttributes.addFlashAttribute("mensajeExito", "¡La fuente ha sido configurada correctamente!. ");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError", "Ha ocurrido un error al querer configurar la fuente. Por favor, intetnalo más tarde. " + e.getMessage());
        }

        return "redirect:/admin/configuracion";
    }

    @PostMapping("/admin/categoria")
    public String crearCategoria(@ModelAttribute("crearCategoria")  CategoriaOutputDTO categoriaOutputDTO,
                                 RedirectAttributes redirectAttributes,
                                 HttpSession httpSession) {

        System.out.println("La categoría a crear es: " + categoriaOutputDTO);
        try {
            String token = gestionarToken(httpSession);
            CategoriaInputDTO categoriaCreada = clienteLivianoService.crearCategoria(categoriaOutputDTO, token);
            redirectAttributes.addFlashAttribute("mensajeExito", "¡La categoría '" + categoriaCreada.getNombreCategoria() + "' ha sido creada correctamente!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError", "Ha ocurrido un error al intentar crear la categoría. " + e.getMessage());
        }
        System.out.println("TERMINA3");
        return "redirect:/admin/configuracion";
    }

// *-----------MÉTODOS PRIVADOS------------*

    private Long gestionarId(HttpSession httpSession){
        Object idUsuarioObj = httpSession.getAttribute("idUsuario");
        if (idUsuarioObj != null) {
            return Long.valueOf(idUsuarioObj.toString());
        } else {
            return null;
        }
    }

    private String gestionarToken(HttpSession httpSession){
        String tokenRaw = (String) httpSession.getAttribute("accessToken"); // <--- La key exacta

        return "Bearer " + tokenRaw;
    }

    private void definirIdAceptados(List<HechoInputDTO> hechosDinamica, List<HechoInputDTO> hechosAgregador)
    {
        List<HechoInputDTO> hechosAceptados = hechosDinamica.stream().filter(h -> h.getEstado().name().equals("APROBADO")).toList();

        for(HechoInputDTO h : hechosAceptados)
        {
            HechoInputDTO hechoEnAgregador = hechosAgregador.stream().filter(hechoAgregador -> Objects.equals(hechoAgregador.getIdOrigen(), h.getIdOrigen())).findFirst().orElse(null);

            if( hechoEnAgregador == null )
            {
                throw new ServiceException("Ha ocurrido una excepción a la hora de reasignar el id del hecho");
            }
            h.setIdHecho(hechoEnAgregador.getIdOrigen());
            h.setIdOrigen(hechoEnAgregador.getIdHecho());
        }
    }

    @GetMapping("/categorias")
    @ResponseBody
    public List<CategoriaInputDTO> obtenerCategorias() {
        // Acá llamás a tu servicio real
        return clienteLivianoService.obtenerCategorias();
    }
}
