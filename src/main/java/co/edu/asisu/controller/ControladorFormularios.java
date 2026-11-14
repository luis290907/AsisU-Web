package co.edu.asisu.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import co.edu.asisu.service.ReglaNegocioException;

final class ControladorFormularios {
    private ControladorFormularios() { }

    static String ejecutar(Runnable operacion, String destino, RedirectAttributes mensajes) {
        try {
            operacion.run();
            mensajes.addFlashAttribute("mensajeExito", "La operación se completó correctamente.");
        } catch (ReglaNegocioException | IllegalArgumentException ex) {
            mensajes.addFlashAttribute("mensajeError", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            mensajes.addFlashAttribute("mensajeError",
                    "No se pudo guardar: el código está duplicado o el registro está relacionado con otros datos.");
        }
        return "redirect:" + destino;
    }
}
