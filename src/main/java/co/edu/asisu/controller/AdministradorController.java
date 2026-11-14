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
@RequestMapping("/admin")
public class AdministradorController {
    private final UsuarioServicio usuarios;
    private final AsignaturaServicio asignaturas;
    private final GrupoServicio grupos;
    private final InscripcionServicio inscripciones;
    private final SesionServicio sesiones;
    private final AsistenciaServicio asistencias;
    private final ReporteServicio reportes;

    public AdministradorController(UsuarioServicio usuarios, AsignaturaServicio asignaturas,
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

    @GetMapping({"", "/", "/panel"})
    public String panel(Authentication auth, Model model,
            @RequestParam(required = false) String reporte,
            @RequestParam(required = false) String codigo) {
        String actor = auth.getName();
        model.addAttribute("perfil", usuarios.buscarUsuario(actor, actor));
        model.addAttribute("usuarios", usuarios.consultarUsuarios(actor));
        model.addAttribute("asignaturas", asignaturas.consultar(actor));
        model.addAttribute("grupos", grupos.consultar(actor));
        model.addAttribute("inscripciones", inscripciones.consultar(actor));
        model.addAttribute("sesiones", sesiones.consultar(actor));
        model.addAttribute("asistencias", asistencias.consultarTodas(actor));
        model.addAttribute("resumenGeneral", reportes.general(actor).resumen());
        if (reporte != null && codigo != null && !codigo.isBlank()) {
            try {
                switch (reporte) {
                    case "grupo" -> model.addAttribute("informe", reportes.porGrupo(actor, codigo));
                    case "asignatura" -> model.addAttribute("informe", reportes.porAsignatura(actor, codigo));
                    case "estudiante" -> model.addAttribute("informe", reportes.porEstudiante(actor, codigo));
                    default -> model.addAttribute("mensajeError", "Tipo de reporte no válido.");
                }
            } catch (RuntimeException ex) {
                model.addAttribute("mensajeError", ex.getMessage());
            }
        }
        return "panel-administrador";
    }

    @PostMapping("/estudiantes")
    public String registrarEstudiante(Authentication auth, RedirectAttributes flash,
            @RequestParam String codigo, @RequestParam String nombres, @RequestParam String apellidos,
            @RequestParam String correo, @RequestParam String contrasena,
            @RequestParam String programa, @RequestParam String semestre,
            @RequestParam String codigoPrograma) {
        return ControladorFormularios.ejecutar(() -> usuarios.registrarEstudiante(auth.getName(), codigo,
                nombres, apellidos, correo, contrasena, programa, semestre, codigoPrograma),
                "/admin#usuarios", flash);
    }

    @PostMapping("/docentes")
    public String registrarDocente(Authentication auth, RedirectAttributes flash,
            @RequestParam String codigo, @RequestParam String nombres, @RequestParam String apellidos,
            @RequestParam String correo, @RequestParam String contrasena,
            @RequestParam String codigoDocente, @RequestParam String profesion,
            @RequestParam String departamento) {
        return ControladorFormularios.ejecutar(() -> usuarios.registrarDocente(auth.getName(), codigo,
                nombres, apellidos, correo, contrasena, codigoDocente, profesion, departamento),
                "/admin#usuarios", flash);
    }

    @PostMapping("/usuarios/{codigo}/editar")
    public String editarUsuario(Authentication auth, @PathVariable String codigo,
            RedirectAttributes flash, @RequestParam String nombres, @RequestParam String apellidos,
            @RequestParam String correo) {
        return ControladorFormularios.ejecutar(() -> usuarios.editarDatosBasicos(auth.getName(), codigo,
                nombres, apellidos, correo), "/admin#usuarios", flash);
    }

    @PostMapping("/usuarios/{codigo}/estado")
    public String estadoUsuario(Authentication auth, @PathVariable String codigo,
            RedirectAttributes flash, @RequestParam boolean activo) {
        return ControladorFormularios.ejecutar(() -> usuarios.cambiarEstadoCuenta(auth.getName(), codigo, activo),
                "/admin#usuarios", flash);
    }

    @PostMapping("/asignaturas")
    public String crearAsignatura(Authentication auth, RedirectAttributes flash,
            @RequestParam String codigo, @RequestParam String nombre,
            @RequestParam(required = false) String descripcion, @RequestParam String codigoDocente) {
        return ControladorFormularios.ejecutar(() -> asignaturas.registrar(auth.getName(), codigo,
                nombre, descripcion, codigoDocente), "/admin#academico", flash);
    }

    @PostMapping("/asignaturas/{codigo}/editar")
    public String editarAsignatura(Authentication auth, @PathVariable String codigo,
            RedirectAttributes flash, @RequestParam String nombre,
            @RequestParam(required = false) String descripcion) {
        return ControladorFormularios.ejecutar(() -> asignaturas.editar(auth.getName(), codigo, nombre, descripcion),
                "/admin#academico", flash);
    }

    @PostMapping("/asignaturas/{codigo}/estado")
    public String estadoAsignatura(Authentication auth, @PathVariable String codigo,
            RedirectAttributes flash, @RequestParam boolean activa) {
        return ControladorFormularios.ejecutar(() -> asignaturas.cambiarEstado(auth.getName(), codigo, activa),
                "/admin#academico", flash);
    }

    @PostMapping("/grupos")
    public String crearGrupo(Authentication auth, RedirectAttributes flash,
            @RequestParam String codigo, @RequestParam String nombre, @RequestParam String horario,
            @RequestParam String codigoAsignatura) {
        return ControladorFormularios.ejecutar(() -> grupos.registrar(auth.getName(), codigo, nombre,
                horario, codigoAsignatura), "/admin#academico", flash);
    }

    @PostMapping("/grupos/{codigo}/editar")
    public String editarGrupo(Authentication auth, @PathVariable String codigo,
            RedirectAttributes flash, @RequestParam String nombre, @RequestParam String horario) {
        return ControladorFormularios.ejecutar(() -> grupos.editar(auth.getName(), codigo, nombre, horario),
                "/admin#academico", flash);
    }

    @PostMapping("/grupos/{codigo}/estado")
    public String estadoGrupo(Authentication auth, @PathVariable String codigo,
            RedirectAttributes flash, @RequestParam boolean activo) {
        return ControladorFormularios.ejecutar(() -> grupos.cambiarEstado(auth.getName(), codigo, activo),
                "/admin#academico", flash);
    }

    @PostMapping("/inscripciones")
    public String inscribir(Authentication auth, RedirectAttributes flash,
            @RequestParam String codigo, @RequestParam String codigoEstudiante,
            @RequestParam String codigoAsignatura, @RequestParam String codigoGrupo,
            @RequestParam String fecha, @RequestParam String metodo) {
        return ControladorFormularios.ejecutar(() -> inscripciones.inscribir(auth.getName(), codigo,
                codigoEstudiante, codigoAsignatura, codigoGrupo, fecha, metodo),
                "/admin#inscripciones", flash);
    }

    @PostMapping("/inscripciones/{codigo}/estado")
    public String estadoInscripcion(Authentication auth, @PathVariable String codigo,
            RedirectAttributes flash, @RequestParam boolean activa) {
        return ControladorFormularios.ejecutar(() -> inscripciones.cambiarEstado(auth.getName(), codigo, activa),
                "/admin#inscripciones", flash);
    }
}
