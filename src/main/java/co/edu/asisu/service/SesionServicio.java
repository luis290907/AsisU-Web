package co.edu.asisu.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import co.edu.asisu.model.Administrador;
import co.edu.asisu.model.Asignatura;
import co.edu.asisu.model.Docente;
import co.edu.asisu.model.Estudiante;
import co.edu.asisu.model.Grupo;
import co.edu.asisu.model.Inscripcion;
import co.edu.asisu.model.Sesion;
import co.edu.asisu.model.Usuario;
import co.edu.asisu.repository.InscripcionRepository;
import co.edu.asisu.repository.SesionRepository;

@Service
public class SesionServicio {
    private final SesionRepository sesiones;
    private final InscripcionRepository inscripciones;
    private final AsignaturaServicio asignaturaServicio;
    private final GrupoServicio grupoServicio;
    private final AccesoServicio acceso;

    public SesionServicio(SesionRepository sesiones, InscripcionRepository inscripciones,
            AsignaturaServicio asignaturaServicio, GrupoServicio grupoServicio, AccesoServicio acceso) {
        this.sesiones = sesiones;
        this.inscripciones = inscripciones;
        this.asignaturaServicio = asignaturaServicio;
        this.grupoServicio = grupoServicio;
        this.acceso = acceso;
    }

    @Transactional
    public Sesion crear(String codigoActor, String codigoSesion, String codigoAsignatura,
            String codigoGrupo, String fecha, String horaInicio, String horaFin, String tema) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        if (!(actor instanceof Administrador) && !(actor instanceof Docente)) {
            throw new ReglaNegocioException("Solo un docente o administrador puede crear sesiones.");
        }
        Asignatura asignatura = asignaturaServicio.obtener(codigoAsignatura);
        Grupo grupo = grupoServicio.obtener(codigoGrupo);
        acceso.exigirAdministradorODocentePropietario(actor, asignatura.getDocente());
        if (!grupo.getAsignatura().getCodigo().equalsIgnoreCase(asignatura.getCodigo())) {
            throw new ReglaNegocioException("El grupo no pertenece a la asignatura seleccionada.");
        }
        if (!asignatura.isEstado() || !grupo.isEstado() || !asignatura.getDocente().isEstado()) {
            throw new ReglaNegocioException("Solo se pueden crear sesiones para asignaturas y grupos activos de un docente activo.");
        }
        String id = Validaciones.codigo(codigoSesion, "El código de sesión");
        if (sesiones.existsByCodigoIgnoreCase(id)) throw new ReglaNegocioException("El código de sesión ya existe.");
        LocalDate dia = Validaciones.fecha(fecha, "La fecha");
        LocalTime inicio = Validaciones.hora(horaInicio, "La hora de inicio");
        LocalTime fin = Validaciones.hora(horaFin, "La hora de finalización");
        validarRango(inicio, fin);
        Sesion sesion = new Sesion(id, asignatura, grupo, dia, inicio, fin,
                Validaciones.obligatorio(tema, "El tema", 300));
        return sesiones.save(sesion);
    }

    @Transactional(readOnly = true)
    public List<Sesion> consultar(String codigoActor) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        if (actor instanceof Administrador) return sesiones.findAll();
        if (actor instanceof Docente docente) {
            return sesiones.findByAsignatura_Docente_CodigoDocenteIgnoreCase(docente.getCodigoDocente());
        }
        if (actor instanceof Estudiante estudiante) {
            LinkedHashMap<String, Sesion> resultado = new LinkedHashMap<>();
            for (Inscripcion inscripcion : inscripciones.findByEstudiante_CodigoIgnoreCase(estudiante.getCodigo())) {
                if (!"Activa".equalsIgnoreCase(inscripcion.getEstado())) continue;
                for (Sesion sesion : sesiones.findByGrupo_CodigoIgnoreCase(inscripcion.getGrupo().getCodigo())) {
                    if (sesion.getAsignatura().getCodigo().equalsIgnoreCase(inscripcion.getAsignatura().getCodigo())) {
                        resultado.putIfAbsent(sesion.getCodigo().toLowerCase(java.util.Locale.ROOT), sesion);
                    }
                }
            }
            return List.copyOf(resultado.values());
        }
        throw new ReglaNegocioException("Rol no autorizado.");
    }

    @Transactional(readOnly = true)
    public Sesion buscar(String codigoActor, String codigoSesion) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        Sesion sesion = obtener(codigoSesion);
        autorizarLectura(actor, sesion);
        return sesion;
    }

    @Transactional
    public Sesion editarProgramada(String codigoActor, String codigoSesion, String fecha,
            String horaInicio, String horaFin, String tema) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        Sesion sesion = obtener(codigoSesion);
        autorizarGestion(actor, sesion);
        if (!"Programada".equalsIgnoreCase(sesion.getEstado())) {
            throw new ReglaNegocioException("Solo se pueden editar sesiones programadas.");
        }
        LocalTime inicio = Validaciones.hora(horaInicio, "La hora de inicio");
        LocalTime fin = Validaciones.hora(horaFin, "La hora de finalización");
        validarRango(inicio, fin);
        sesion.setFecha(Validaciones.fecha(fecha, "La fecha"));
        sesion.setHoraInicio(inicio);
        sesion.setHoraFin(fin);
        sesion.setTema(Validaciones.obligatorio(tema, "El tema", 300));
        return sesiones.save(sesion);
    }

    @Transactional
    public Sesion cancelar(String codigoActor, String codigoSesion) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        Sesion sesion = obtener(codigoSesion);
        autorizarGestion(actor, sesion);
        if ("Finalizada".equalsIgnoreCase(sesion.getEstado())) {
            throw new ReglaNegocioException("No se puede cancelar una sesión finalizada.");
        }
        if ("Cancelada".equalsIgnoreCase(sesion.getEstado())) return sesion;
        sesion.setEstado("Cancelada");
        return sesiones.save(sesion);
    }

    @Transactional
    public Sesion iniciar(String codigoActor, String codigoSesion) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        Sesion sesion = obtener(codigoSesion);
        autorizarGestion(actor, sesion);
        if (!"Programada".equalsIgnoreCase(sesion.getEstado())) {
            throw new ReglaNegocioException("Solo se puede iniciar una sesión programada.");
        }
        sesion.setEstado("En curso");
        return sesiones.save(sesion);
    }

    @Transactional
    public Sesion finalizar(String codigoActor, String codigoSesion) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        Sesion sesion = obtener(codigoSesion);
        autorizarGestion(actor, sesion);
        if (!"En curso".equalsIgnoreCase(sesion.getEstado())) {
            throw new ReglaNegocioException("Solo se puede finalizar una sesión que esté en curso.");
        }
        sesion.setEstado("Finalizada");
        return sesiones.save(sesion);
    }

    @Transactional(readOnly = true)
    Sesion obtener(String codigo) {
        String id = Validaciones.codigo(codigo, "El código de sesión");
        return sesiones.findFirstByCodigoIgnoreCase(id)
                .orElseThrow(() -> new ReglaNegocioException("La sesión no existe."));
    }

    private void autorizarLectura(Usuario actor, Sesion sesion) {
        if (actor instanceof Administrador) return;
        if (actor instanceof Docente) {
            acceso.puedeGestionarDocente(actor, sesion.getAsignatura().getDocente());
            return;
        }
        if (actor instanceof Estudiante estudiante) {
            boolean inscrito = inscripciones.findByEstudiante_CodigoIgnoreCase(estudiante.getCodigo()).stream()
                    .anyMatch(i -> "Activa".equalsIgnoreCase(i.getEstado())
                            && i.getGrupo().getCodigo().equalsIgnoreCase(sesion.getGrupo().getCodigo())
                            && i.getAsignatura().getCodigo().equalsIgnoreCase(sesion.getAsignatura().getCodigo()));
            if (inscrito) return;
        }
        throw new ReglaNegocioException("No tiene permiso para consultar esta sesión.");
    }

    private void autorizarGestion(Usuario actor, Sesion sesion) {
        acceso.exigirAdministradorODocentePropietario(actor, sesion.getAsignatura().getDocente());
    }

    private void validarRango(LocalTime inicio, LocalTime fin) {
        if (!fin.isAfter(inicio)) throw new ReglaNegocioException("La hora de finalización debe ser posterior a la hora de inicio.");
    }
}
