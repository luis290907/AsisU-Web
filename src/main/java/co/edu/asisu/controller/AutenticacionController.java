package co.edu.asisu.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AutenticacionController {
    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) return "login";
        if (!authentication.isAuthenticated()) return "login";
        return PaginaController.destinoPorRol(authentication);
    }
}
