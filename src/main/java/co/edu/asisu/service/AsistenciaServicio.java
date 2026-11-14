package co.edu.asisu.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import co.edu.asisu.model.Administrador;
import co.edu.asisu.model.Asistencia;
import co.edu.asisu.model.Docente;
import co.edu.asisu.model.Estudiante;
import co.edu.asisu.model.Sesion;
import co.edu.asisu.model.Usuario;
import co.edu.asisu.repository.AsistenciaRepository;
import co.edu.asisu.repository.EstudianteRepository;

@Service
public class AsistenciaServicio {
    private final AsistenciaRepository asistencias;
    private final EstudianteRepository estudiantes;
    private final SesionServicio sesionServicio;
    private final InscripcionServicio inscripcionServicio;
    private final AsignaturaServicio asignaturaServicio;
    private final AccesoServicio acceso;

    public AsistenciaServicio(AsistenciaRepository asistencias, EstudianteRepository estudiantes,
            SesionServicio sesionServicio, InscripcionServicio inscripcionServicio,
            AsignaturaServicio asignaturaServicio, AccesoServicio acceso) {
        this.asistencias = asistencias;
        this.estudiantes = estudiantes;
        this.sesionServicio = sesionServicio;
        this.inscripcionServicio = inscripcionServicio;
        this.asignaturaServicio = asignaturaServicio;
        this.acceso = acceso;
    }

    @Transactional
    public Asistencia registrar(String codigoActor, String codigoAsistencia, String codigoSesion,
            String codigoEstudiante, String fecha, String estado) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        if (!(actor instanceof Administrador) && !(actor instanceof Docente)) {
            throw new ReglaNegocioException("Solo el docente responsable o un administrador puede registrar asistencia.");
        }
        Sesion sesion = sesionServicio.buscar(codigoActor, codigoSesion);
        if ("Cancelada".equalsIgnoreCase(sesion.getEstado())) {
            throw new ReglaNegocioException("No se puede registrar asistencia en una sesión cancelada.");
        }
        String idEstudiante = Validaciones.codigo(codigoEstudiante, "El código del estudiante");
        Estudiante estudiante = estudiantes.findFirstByCodigoIgnoreCase(idEstudiante)
                .orElseThrow(() -> new ReglaNegocioException("El estudiante no existe."));
        if (!estudiante.isEstado()) throw new ReglaNegocioException("El estudiante está inactivo.");
        boolean inscrito = inscripcionServicio.consultarGrupo(codigoActor, sesion.getGrupo().getCodigo()).stream()
                .anyMatch(i -> i.getEstudiante().getCodigo().equalsIgnoreCase(estudiante.getCodigo())
                        && "Activa".equalsIgnoreCase(i.getEstado())
                        && i.getAsignatura().getCodigo().equalsIgnoreCase(sesion.getAsignatura().getCodigo()));
        if (!inscrito) throw new ReglaNegocioException("El estudiante no tiene inscripción activa en el grupo de esta sesión.");
        if (!Validaciones.fecha(fecha, "La fecha de asistencia").equals(sesion.getFecha())) {
            throw new ReglaNegocioException("La fecha de asistencia debe coincidir con la sesión.");
        }
        String id = Validaciones.codigo(codigoAsistencia, "El código de asistencia");
        if (asistencias.existsByCodigoIgnoreCase(id)) throw new ReglaNegocioException("El código de asistencia ya existe.");
        if (asistencias.existsByEstudiante_CodigoIgnoreCaseAndSesion_CodigoIgnoreCase(
                estudiante.getCodigo(), sesion.getCodigo())) {
            throw new ReglaNegocioException("Ya existe asistencia para este estudiante y sesión.");
        }
        return asistencias.save(new Asistencia(id, estudiante, sesion, sesion.getFecha(),
                Validaciones.estadoAsistencia(estado)));
    }

    @Transactional(readOnly = true)
    public List<Asistencia> consultarSesion(String codigoActor, String codigoSesion) {
        Sesion sesion = sesionServicio.buscar(codigoActor, codigoSesion);
        if (acceso.usuarioActivo(codigoActor) instanceof Estudiante) {
            return asistencias.findBySesion_CodigoIgnoreCase(sesion.getCodigo()).stream()
                    .filter(a -> a.getEstudiante().getCodigo().equalsIgnoreCase(codigoActor)).toList();
        }
        return asistencias.findBySesion_CodigoIgnoreCase(sesion.getCodigo());
    }

    @Transactional(readOnly = true)
    public List<RegistroAsistenciaResumen> consultarHistorialEstudiante(
            String codigoActor, String codigoEstudiante) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        String id = Validaciones.codigo(codigoEstudiante, "El código del estudiante");
        Estudiante estudiante = estudiantes.findFirstByCodigoIgnoreCase(id)
                .orElseThrow(() -> new ReglaNegocioException("El estudiante no existe."));
        if (actor instanceof Estudiante) {
            acceso.puedeGestionarEstudiante(actor, estudiante);
        } else if (actor instanceof Docente docente) {
            boolean pertenece = inscripcionServicio.consultar(codigoActor).stream()
                    .anyMatch(i -> i.getEstudiante().getCodigo().equalsIgnoreCase(estudiante.getCodigo()));
            if (!pertenece) throw new ReglaNegocioException("El estudiante no pertenece a sus grupos.");
        } else if (!(actor instanceof Administrador)) {
            throw new ReglaNegocioException("Rol no autorizado.");
        }
        var registros = asistencias.findByEstudiante_CodigoIgnoreCase(estudiante.getCodigo());
        if (actor instanceof Docente docente) {
            registros = registros.stream().filter(a -> a.getSesion().getAsignatura().getDocente()
                    .getCodigoDocente().equalsIgnoreCase(docente.getCodigoDocente())).toList();
        }
        return registros.stream()
                .map(this::resumen).toList();
    }

    @Transactional
    public Asistencia corregir(String codigoActor, String codigoAsistencia, String nuevoEstado,
                               String observacion) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        Asistencia asistencia = obtener(codigoAsistencia);
        if (actor instanceof Administrador) {
            // Acceso general de supervisión.
        } else if (actor instanceof Docente) {
            sesionServicio.buscar(codigoActor, asistencia.getSesion().getCodigo());
        } else {
            throw new ReglaNegocioException("El estudiante no puede corregir sus asistencias.");
        }
        asistencia.setEstado(Validaciones.estadoAsistencia(nuevoEstado));
        if (observacion != null) asistencia.setObservacion(Validaciones.obligatorio(observacion,
                "La observación", 1000));
        return asistencias.save(asistencia);
    }

    @Transactional(readOnly = true)
    public List<Asistencia> consultarTodas(String codigoActor) {
        acceso.administrador(codigoActor);
        return asistencias.findAll();
    }

    @Transactional(readOnly = true)
    public List<Asistencia> consultar(String codigoActor) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        if (actor instanceof Administrador) return asistencias.findAll();
        if (actor instanceof Docente docente) {
            return asistencias.findBySesion_Asignatura_Docente_CodigoDocenteIgnoreCase(docente.getCodigoDocente());
        }
        if (actor instanceof Estudiante estudiante) {
            return asistencias.findByEstudiante_CodigoIgnoreCase(estudiante.getCodigo());
        }
        throw new ReglaNegocioException("Rol no autorizado.");
    }

    @Transactional(readOnly = true)
    public List<Asistencia> consultarGrupo(String codigoActor, String codigoGrupo) {
        inscripcionServicio.consultarGrupo(codigoActor, codigoGrupo); // comprueba admin o docente propietario
        return asistencias.findBySesion_Grupo_CodigoIgnoreCase(
                Validaciones.codigo(codigoGrupo, "El código del grupo"));
    }

    @Transactional(readOnly = true)
    public List<Asistencia> consultarAsignatura(String codigoActor, String codigoAsignatura) {
        var asignatura = asignaturaServicio.buscar(codigoActor, codigoAsignatura);
        return asistencias.findBySesion_Asignatura_CodigoIgnoreCase(asignatura.getCodigo());
    }

    @Transactional(readOnly = true)
    public ResumenAsistencia resumenSesion(String codigoActor, String codigoSesion) {
        return ResumenAsistencia.calcular(consultarSesion(codigoActor, codigoSesion));
    }

    @Transactional(readOnly = true)
    Asistencia obtener(String codigo) {
        String id = Validaciones.codigo(codigo, "El código de asistencia");
        return asistencias.findFirstByCodigoIgnoreCase(id)
                .orElseThrow(() -> new ReglaNegocioException("El registro de asistencia no existe."));
    }

    private RegistroAsistenciaResumen resumen(Asistencia asistencia) {
        return new RegistroAsistenciaResumen(asistencia.getCodigo(), asistencia.getEstudiante().getCodigo(),
                asistencia.getEstudiante().getNombreCompleto(), asistencia.getSesion().getCodigo(),
                asistencia.getSesion().getAsignatura().getNombre(), asistencia.getSesion().getGrupo().getNombre(),
                asistencia.getFecha(), asistencia.getEstado(), asistencia.getObservacion());
    }
}
