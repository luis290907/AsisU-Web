package co.edu.asisu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;

@Controller
public class PaginaController {

    @GetMapping("/")
    public String inicio(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) return "redirect:/login";
        return destinoPorRol(authentication);
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() { return "acceso-denegado"; }

    @GetMapping("/panel/administrador")
    public String irPanelAdministrador() { return "redirect:/admin"; }

    @GetMapping("/panel/docente")
    public String irPanelDocente() { return "redirect:/docente"; }

    @GetMapping("/panel/estudiante")
    public String irPanelEstudiante() { return "redirect:/estudiante"; }

    static String destinoPorRol(Authentication authentication) {
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"))) {
            return "redirect:/panel/administrador";
        }
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_DOCENTE"))) {
            return "redirect:/panel/docente";
        }
        return "redirect:/panel/estudiante";
    }
}
