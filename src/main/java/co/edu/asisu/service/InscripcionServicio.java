package co.edu.asisu.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import co.edu.asisu.model.Administrador;
import co.edu.asisu.model.Docente;
import co.edu.asisu.model.Estudiante;
import co.edu.asisu.model.Grupo;
import co.edu.asisu.model.Inscripcion;
import co.edu.asisu.model.Usuario;
import co.edu.asisu.repository.InscripcionRepository;

@Service
public class InscripcionServicio {
    private final InscripcionRepository inscripciones;
    private final AsignaturaServicio asignaturaServicio;
    private final GrupoServicio grupoServicio;
    private final AccesoServicio acceso;

    public InscripcionServicio(InscripcionRepository inscripciones,
            AsignaturaServicio asignaturaServicio, GrupoServicio grupoServicio, AccesoServicio acceso) {
        this.inscripciones = inscripciones;
        this.asignaturaServicio = asignaturaServicio;
        this.grupoServicio = grupoServicio;
        this.acceso = acceso;
    }

    @Transactional
    public Inscripcion inscribir(String codigoActor, String codigoInscripcion,
            String codigoEstudiante, String codigoAsignatura, String codigoGrupo,
            String fecha, String metodo) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        String idEstudiante = Validaciones.codigo(codigoEstudiante, "El código del estudiante");
        if (actor instanceof Estudiante estudianteActor) {
            if (!estudianteActor.getCodigo().equalsIgnoreCase(idEstudiante)) {
                throw new ReglaNegocioException("Un estudiante solo puede inscribirse a sí mismo.");
            }
        } else if (!(actor instanceof Administrador)) {
            throw new ReglaNegocioException("Solo el estudiante o un administrador puede registrar la inscripción.");
        }
        Estudiante estudiante = acceso.estudiante(idEstudiante);
        co.edu.asisu.model.Asignatura asignatura = asignaturaServicio.obtener(codigoAsignatura);
        Grupo grupo = grupoServicio.obtener(codigoGrupo);
        if (!grupo.getAsignatura().getCodigo().equalsIgnoreCase(asignatura.getCodigo())) {
            throw new ReglaNegocioException("El grupo no pertenece a la asignatura seleccionada.");
        }
        if (!asignatura.isEstado() || !grupo.isEstado()) {
            throw new ReglaNegocioException("No se puede inscribir en una asignatura o grupo inactivo.");
        }
        String id = Validaciones.codigo(codigoInscripcion, "El código de inscripción");
        if (inscripciones.existsByCodigoIgnoreCase(id)) throw new ReglaNegocioException("El código de inscripción ya existe.");
        if (inscripciones.existsByEstudiante_CodigoIgnoreCaseAndGrupo_CodigoIgnoreCase(
                estudiante.getCodigo(), grupo.getCodigo())) {
            throw new ReglaNegocioException("El estudiante ya tiene una inscripción en este grupo.");
        }
        Inscripcion inscripcion = new Inscripcion(id, estudiante, asignatura, grupo,
                Validaciones.fecha(fecha, "La fecha de inscripción"),
                Validaciones.obligatorio(metodo, "El método de inscripción", 60));
        return inscripciones.save(inscripcion);
    }

    @Transactional
    public Inscripcion inscribirPropia(String codigoActor, String codigoInscripcion,
            String codigoGrupo, String fecha) {
        Estudiante estudiante = acceso.estudiante(codigoActor);
        Grupo grupo = grupoServicio.obtener(codigoGrupo);
        return inscribir(codigoActor, codigoInscripcion, estudiante.getCodigo(),
                grupo.getAsignatura().getCodigo(), grupo.getCodigo(), fecha, "WEB");
    }

    @Transactional(readOnly = true)
    public List<Inscripcion> consultar(String codigoActor) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        if (actor instanceof Administrador) return inscripciones.findAll();
        if (actor instanceof Estudiante estudiante) {
            return inscripciones.findByEstudiante_CodigoIgnoreCase(estudiante.getCodigo());
        }
        if (actor instanceof Docente docente) {
            return inscripciones.findByGrupo_Asignatura_Docente_CodigoDocenteIgnoreCase(
                    docente.getCodigoDocente());
        }
        throw new ReglaNegocioException("Rol no autorizado.");
    }

    @Transactional(readOnly = true)
    public List<Inscripcion> consultarGrupo(String codigoActor, String codigoGrupo) {
        Grupo grupo = grupoServicio.buscar(codigoActor, codigoGrupo);
        return inscripciones.findByGrupo_CodigoIgnoreCase(grupo.getCodigo());
    }

    @Transactional
    public Inscripcion cambiarEstado(String codigoActor, String codigoInscripcion, boolean activa) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        Inscripcion inscripcion = obtener(codigoInscripcion);
        if (actor instanceof Administrador) {
            // Administrador puede supervisar cualquier inscripción.
        } else if (actor instanceof Estudiante estudiante) {
            if (!estudiante.getCodigo().equalsIgnoreCase(inscripcion.getEstudiante().getCodigo())) {
                throw new ReglaNegocioException("No puede modificar la inscripción de otro estudiante.");
            }
        } else if (actor instanceof Docente docente) {
            acceso.puedeGestionarDocente(actor, inscripcion.getGrupo().getAsignatura().getDocente());
        } else {
            throw new ReglaNegocioException("Rol no autorizado.");
        }
        if (activa) {
            if (!inscripcion.getEstudiante().isEstado()) throw new ReglaNegocioException("No se puede reactivar: el estudiante está inactivo.");
            if (!inscripcion.getGrupo().isEstado() || !inscripcion.getAsignatura().isEstado()) {
                throw new ReglaNegocioException("No se puede reactivar: la asignatura o el grupo están inactivos.");
            }
            inscripcion.reactivar();
        } else {
            inscripcion.cancelar();
        }
        return inscripciones.save(inscripcion);
    }

    @Transactional(readOnly = true)
    Inscripcion obtener(String codigo) {
        String id = Validaciones.codigo(codigo, "El código de inscripción");
        return inscripciones.findFirstByCodigoIgnoreCase(id)
                .orElseThrow(() -> new ReglaNegocioException("La inscripción no existe."));
    }
}
