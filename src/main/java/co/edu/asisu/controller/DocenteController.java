package co.edu.asisu.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import co.edu.asisu.service.AsignaturaServicio;
import co.edu.asisu.service.AsistenciaServicio;
import co.edu.asisu.service.GrupoServicio;
import co.edu.asisu.service.InscripcionServicio;
import co.edu.asisu.service.ReporteServicio;
import co.edu.asisu.service.SesionServicio;
import co.edu.asisu.service.UsuarioServicio;

@Controller
@RequestMapping("/docente")
public class DocenteController {
    private final UsuarioServicio usuarios;
    private final AsignaturaServicio asignaturas;
    private final GrupoServicio grupos;
    private final InscripcionServicio inscripciones;
    private final SesionServicio sesiones;
    private final AsistenciaServicio asistencias;
    private final ReporteServicio reportes;

    public DocenteController(UsuarioServicio usuarios, AsignaturaServicio asignaturas,
            GrupoServicio grupos, InscripcionServicio inscripciones, SesionServicio sesiones,
            AsistenciaServicio asistencias, ReporteServicio reportes) {
        this.usuarios = usuarios;
        this.asignaturas = asignaturas;
        this.grupos = grupos;
        this.inscripciones = inscripciones;
        this.sesiones = sesiones;
        this.asistencias = asistencias;
        this.reportes = reportes;
    }

    @GetMapping({"", "/"})
    public String panel(Authentication auth, Model model,
            @RequestParam(required = false) String tipoReporte,
            @RequestParam(required = false) String codigoReporte) {
        String actor = auth.getName();
        model.addAttribute("perfil", usuarios.buscarUsuario(actor, actor));
        model.addAttribute("asignaturas", asignaturas.consultar(actor));
        model.addAttribute("grupos", grupos.consultar(actor));
        model.addAttribute("inscripciones", inscripciones.consultar(actor));
        model.addAttribute("sesiones", sesiones.consultar(actor));
        model.addAttribute("asistencias", asistencias.consultar(actor));
        if (tipoReporte != null && codigoReporte != null && !codigoReporte.isBlank()) {
            try {
                if (tipoReporte.equals("grupo")) model.addAttribute("informe", reportes.porGrupo(actor, codigoReporte));
                else if (tipoReporte.equals("asignatura")) model.addAttribute("informe", reportes.porAsignatura(actor, codigoReporte));
                else model.addAttribute("mensajeError", "Tipo de reporte no válido.");
            } catch (RuntimeException ex) {
                model.addAttribute("mensajeError", ex.getMessage());
            }
        }
        return "panel-docente";
    }

    @PostMapping("/asignaturas")
    public String crearAsignatura(Authentication auth, RedirectAttributes flash,
            @RequestParam String codigo, @RequestParam String nombre,
            @RequestParam(required = false) String descripcion) {
        return ControladorFormularios.ejecutar(() -> asignaturas.registrar(auth.getName(), codigo,
                nombre, descripcion, null), "/docente#asignaturas", flash);
    }

    @PostMapping("/asignaturas/{codigo}/editar")
    public String editarAsignatura(Authentication auth, @PathVariable String codigo,
            RedirectAttributes flash, @RequestParam String nombre,
            @RequestParam(required = false) String descripcion) {
        return ControladorFormularios.ejecutar(() -> asignaturas.editar(auth.getName(), codigo,
                nombre, descripcion), "/docente#asignaturas", flash);
    }

    @PostMapping("/asignaturas/{codigo}/estado")
    public String estadoAsignatura(Authentication auth, @PathVariable String codigo,
            RedirectAttributes flash, @RequestParam boolean activa) {
        return ControladorFormularios.ejecutar(() -> asignaturas.cambiarEstado(auth.getName(), codigo, activa),
                "/docente#asignaturas", flash);
    }

    @PostMapping("/grupos")
    public String crearGrupo(Authentication auth, RedirectAttributes flash,
            @RequestParam String codigo, @RequestParam String nombre, @RequestParam String horario,
            @RequestParam String codigoAsignatura) {
        return ControladorFormularios.ejecutar(() -> grupos.registrar(auth.getName(), codigo, nombre,
                horario, codigoAsignatura), "/docente#grupos", flash);
    }

    @PostMapping("/grupos/{codigo}/editar")
    public String editarGrupo(Authentication auth, @PathVariable String codigo,
            RedirectAttributes flash, @RequestParam String nombre, @RequestParam String horario) {
        return ControladorFormularios.ejecutar(() -> grupos.editar(auth.getName(), codigo, nombre, horario),
                "/docente#grupos", flash);
    }

    @PostMapping("/grupos/{codigo}/estado")
    public String estadoGrupo(Authentication auth, @PathVariable String codigo,
            RedirectAttributes flash, @RequestParam boolean activo) {
        return ControladorFormularios.ejecutar(() -> grupos.cambiarEstado(auth.getName(), codigo, activo),
                "/docente#grupos", flash);
    }

    @PostMapping("/sesiones")
    public String crearSesion(Authentication auth, RedirectAttributes flash,
            @RequestParam String codigo, @RequestParam String codigoAsignatura,
            @RequestParam String codigoGrupo, @RequestParam String fecha,
            @RequestParam String horaInicio, @RequestParam String horaFin, @RequestParam String tema) {
        return ControladorFormularios.ejecutar(() -> sesiones.crear(auth.getName(), codigo,
                codigoAsignatura, codigoGrupo, fecha, horaInicio, horaFin, tema),
                "/docente#sesiones", flash);
    }

    @PostMapping("/sesiones/{codigo}/editar")
    public String editarSesion(Authentication auth, @PathVariable String codigo,
            RedirectAttributes flash, @RequestParam String fecha, @RequestParam String horaInicio,
            @RequestParam String horaFin, @RequestParam String tema) {
        return ControladorFormularios.ejecutar(() -> sesiones.editarProgramada(auth.getName(), codigo,
                fecha, horaInicio, horaFin, tema), "/docente#sesiones", flash);
    }

    @PostMapping("/sesiones/{codigo}/estado")
    public String estadoSesion(Authentication auth, @PathVariable String codigo,
            RedirectAttributes flash, @RequestParam String accion) {
        return ControladorFormularios.ejecutar(() -> {
            switch (accion) {
                case "iniciar" -> sesiones.iniciar(auth.getName(), codigo);
                case "finalizar" -> sesiones.finalizar(auth.getName(), codigo);
                case "cancelar" -> sesiones.cancelar(auth.getName(), codigo);
                default -> throw new IllegalArgumentException("Acción de sesión no válida.");
            }
        }, "/docente#sesiones", flash);
    }

    @PostMapping("/asistencias")
    public String registrarAsistencia(Authentication auth, RedirectAttributes flash,
            @RequestParam String codigo, @RequestParam String codigoSesion,
            @RequestParam String codigoEstudiante, @RequestParam String fecha,
            @RequestParam String estado) {
        return ControladorFormularios.ejecutar(() -> asistencias.registrar(auth.getName(), codigo,
                codigoSesion, codigoEstudiante, fecha, estado), "/docente#asistencia", flash);
    }

    @PostMapping("/asistencias/{codigo}/corregir")
    public String corregirAsistencia(Authentication auth, @PathVariable String codigo,
            RedirectAttributes flash, @RequestParam String estado,
            @RequestParam(required = false) String observacion) {
        return ControladorFormularios.ejecutar(() -> asistencias.corregir(auth.getName(), codigo,
                estado, observacion), "/docente#asistencia", flash);
    }
}
