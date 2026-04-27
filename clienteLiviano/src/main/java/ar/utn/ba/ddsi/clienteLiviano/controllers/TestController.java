package ar.utn.ba.ddsi.clienteLiviano.controllers;

import ar.utn.ba.ddsi.clienteLiviano.services.TestApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;

@Controller
@RequiredArgsConstructor
public class TestController {

    private final TestApiService testApiService;

    @GetMapping("/test")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR')")
    public String test(Model model, Authentication authentication) {
        String resultado = testApiService.test();
        model.addAttribute("resultado", resultado);
        model.addAttribute("usuario", authentication.getName());
        return "mapa";
    }
}
