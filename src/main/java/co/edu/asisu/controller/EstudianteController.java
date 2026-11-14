package co.edu.asisu.controller;

import java.time.LocalDate;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import co.edu.asisu.service.AsistenciaServicio;
import co.edu.asisu.service.GrupoServicio;
import co.edu.asisu.service.InscripcionServicio;
import co.edu.asisu.service.ReporteServicio;
import co.edu.asisu.service.SesionServicio;
import co.edu.asisu.service.UsuarioServicio;

@Controller
@RequestMapping("/estudiante")
public class EstudianteController {
    private final UsuarioServicio usuarios;
    private final GrupoServicio grupos;
    private final InscripcionServicio inscripciones;
    private final SesionServicio sesiones;
    private final AsistenciaServicio asistencias;
    private final ReporteServicio reportes;

    public EstudianteController(UsuarioServicio usuarios, GrupoServicio grupos,
            InscripcionServicio inscripciones, SesionServicio sesiones,
            AsistenciaServicio asistencias, ReporteServicio reportes) {
        this.usuarios = usuarios;
        this.grupos = grupos;
        this.inscripciones = inscripciones;
        this.sesiones = sesiones;
        this.asistencias = asistencias;
        this.reportes = reportes;
    }

    @GetMapping({"", "/"})
    public String panel(Authentication auth, Model model) {
        String actor = auth.getName();
        model.addAttribute("perfil", usuarios.buscarUsuario(actor, actor));
        model.addAttribute("inscripciones", inscripciones.consultar(actor));
        model.addAttribute("gruposDisponibles", grupos.consultarDisponiblesParaInscripcion(actor));
        model.addAttribute("sesiones", sesiones.consultar(actor));
        model.addAttribute("historial", asistencias.consultarHistorialEstudiante(actor, actor));
        model.addAttribute("informe", reportes.porEstudiante(actor, actor));
        return "panel-estudiante";
    }

    @PostMapping("/perfil")
    public String actualizarPerfil(Authentication auth, RedirectAttributes flash,
            @RequestParam String nombres, @RequestParam String apellidos, @RequestParam String correo) {
        String actor = auth.getName();
        return ControladorFormularios.ejecutar(() -> usuarios.editarDatosBasicos(actor, actor,
                nombres, apellidos, correo), "/estudiante#perfil", flash);
    }

    @PostMapping("/contrasena")
    public String cambiarContrasena(Authentication auth, RedirectAttributes flash,
            @RequestParam String contrasenaActual, @RequestParam String contrasenaNueva) {
        return ControladorFormularios.ejecutar(() -> usuarios.cambiarContrasenaPropia(auth.getName(),
                contrasenaActual, contrasenaNueva), "/estudiante#perfil", flash);
    }

    @PostMapping("/inscripciones")
    public String inscribirse(Authentication auth, RedirectAttributes flash,
            @RequestParam String codigoGrupo) {
        String codigo = "WEB-" + UUID.randomUUID();
        return ControladorFormularios.ejecutar(() -> inscripciones.inscribirPropia(auth.getName(),
                codigo, codigoGrupo, LocalDate.now().toString()), "/estudiante#asignaturas", flash);
    }

    @PostMapping("/inscripciones/{codigo}/cancelar")
    public String cancelarInscripcion(Authentication auth, @PathVariable String codigo,
            RedirectAttributes flash) {
        return ControladorFormularios.ejecutar(() -> inscripciones.cambiarEstado(auth.getName(), codigo, false),
                "/estudiante#asignaturas", flash);
    }
}
