package ar.utn.ba.ddsi.clienteLiviano.controllers;

import ar.utn.ba.ddsi.clienteLiviano.dto.UsuarioDTO;
import ar.utn.ba.ddsi.clienteLiviano.exceptionHandler.UserAlreadyExistException;
import ar.utn.ba.ddsi.clienteLiviano.services.IClienteLivianoAutenticadorService;
import ar.utn.ba.ddsi.clienteLiviano.services.IClienteLivianoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginController {
    private final IClienteLivianoService clienteLivianoService;
    private final IClienteLivianoAutenticadorService clienteLivianoAutenticadorService;

    public LoginController(IClienteLivianoService clienteLivianoService,
                           IClienteLivianoAutenticadorService clienteLivianoAutenticadorService) {
        this.clienteLivianoService = clienteLivianoService;
        this.clienteLivianoAutenticadorService = clienteLivianoAutenticadorService;
    }

    @GetMapping("/login")
    public String login(){
        return "login";
    }

    @GetMapping("/registrarse")
    public String mostrarFormularioDeRegistro(Model model){
        UsuarioDTO formularioUsuario = new UsuarioDTO();
        model.addAttribute("formularioUsuario", formularioUsuario);

        return "registrarse"; //HTML del formulario de registro
    }

    @PostMapping("/registrarse")
    public String efectuarRegistro(Model model,
                                   @Valid @ModelAttribute("formularioUsuario") UsuarioDTO formularioUsuario,
                                   BindingResult bindingResult,
                                   RedirectAttributes redirectAttributes) {
        if (!formularioUsuario.getContrasenia().equals(formularioUsuario.getRepetirContrasenia())) {
            bindingResult.rejectValue("repetirContrasenia", "error.formularioUsuario", "Las contraseñas no coinciden.");
        }

        if (bindingResult.hasErrors()) {
            return "registrarse";
        }
        try {
            clienteLivianoAutenticadorService.crearUsuario(formularioUsuario);
            redirectAttributes.addFlashAttribute("mensajeExito", "¡Usuario creado correctamente! Ya puedes iniciar sesión.");
            return "redirect:/";
        } catch (UserAlreadyExistException e) {
            bindingResult.rejectValue("usuario", "error.usuario", "El usuario ya existe.");
            model.addAttribute("mensajeError", "No pudimos registrarte porque el usuario ya existe.");
            return "registrarse";
        } catch (Exception e) {
            model.addAttribute("mensajeError", "Error fatal del sistema: " + e.getMessage());
            return "registrarse";
        }
    }
}
