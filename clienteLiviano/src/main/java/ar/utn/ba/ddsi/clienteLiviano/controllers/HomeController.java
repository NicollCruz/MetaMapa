package ar.utn.ba.ddsi.clienteLiviano.controllers;

import ar.utn.ba.ddsi.clienteLiviano.dto.FormularioCreacionDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.CategoriaInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.ColeccionDataInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.PageResponseInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.georef.CiudadInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.HechoInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.input.georef.ProvinciaInputDTO;
import ar.utn.ba.ddsi.clienteLiviano.dto.output.ColeccionDTO;
import ar.utn.ba.ddsi.clienteLiviano.services.IClienteLivianoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
public class HomeController {

    private final IClienteLivianoService clienteLivianoService;

    public HomeController(IClienteLivianoService clienteLivianoService) {
        this.clienteLivianoService = clienteLivianoService;
    }

    @GetMapping("/")
    public String home(Model model) {
        try {
            PageResponseInputDTO<ColeccionDataInputDTO> response = clienteLivianoService.obtenerColecciones(0,3);

            List<HechoInputDTO> hechos = clienteLivianoService.obtenerTodosLosHechos(0, 10).getHechos().subList(0,6);

            List<ColeccionDataInputDTO> colecciones = response.getHechos();

            model.addAttribute("colecciones", colecciones);
            model.addAttribute("hechos", hechos);

            return "index";
        } catch(Exception e){
            model.addAttribute("error", e.getMessage());
            model.addAttribute("contenido", "error-conexion");
            return "error-conexion"; // o cualquier otro template
        }
    }

    // NOTE: Para crear un hecho
    @GetMapping("/contribuir")
    public String contribuir(Model model) {
        try {
            FormularioCreacionDTO nuevoFormulario = new FormularioCreacionDTO();
            model.addAttribute("formulario", nuevoFormulario);

            List<CategoriaInputDTO> categorias = clienteLivianoService.obtenerCategorias();
            model.addAttribute("categorias", categorias);

            // NUEVO: Cargar Provincias para el primer dropdown
            List<ProvinciaInputDTO> provincias = clienteLivianoService.obtenerProvincias();
            model.addAttribute("provincias", provincias);

            return "contribuir";
        } catch(Exception e){
            model.addAttribute("error", e.getMessage());
            model.addAttribute("contenido", "error-conexion");
            return "error-conexion"; // o cualquier otro template
        }
    }

    @GetMapping("/informacion")
    public String informacion_importantes(Model model) {
        return "informacion";
    }

    @GetMapping("/api/ciudades/{provinciaId}")
    @ResponseBody // Importante: esto indica que devolvemos datos, no una vista
    public List<CiudadInputDTO> obtenerCiudadesPorProvincia(@PathVariable Long provinciaId) {
        return clienteLivianoService.obtenerCiudades(provinciaId);
    }
}
