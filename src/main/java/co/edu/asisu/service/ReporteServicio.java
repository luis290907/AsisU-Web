package co.edu.asisu.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import co.edu.asisu.model.Asistencia;
import co.edu.asisu.model.Estudiante;
import co.edu.asisu.model.Grupo;
import co.edu.asisu.model.Asignatura;
import co.edu.asisu.repository.EstudianteRepository;

@Service
public class ReporteServicio {
    private final AsistenciaServicio asistenciaServicio;
    private final GrupoServicio grupoServicio;
    private final AsignaturaServicio asignaturaServicio;
    private final EstudianteRepository estudiantes;

    public ReporteServicio(AsistenciaServicio asistenciaServicio, GrupoServicio grupoServicio,
            AsignaturaServicio asignaturaServicio, EstudianteRepository estudiantes) {
        this.asistenciaServicio = asistenciaServicio;
        this.grupoServicio = grupoServicio;
        this.asignaturaServicio = asignaturaServicio;
        this.estudiantes = estudiantes;
    }

    @Transactional(readOnly = true)
    public InformeAsistencia general(String codigoActor) {
        List<Asistencia> registros = asistenciaServicio.consultarTodas(codigoActor);
        return informe("GENERAL", "SISTEMA", "Sistema AsisU", registros);
    }

    @Transactional(readOnly = true)
    public InformeAsistencia porGrupo(String codigoActor, String codigoGrupo) {
        Grupo grupo = grupoServicio.buscar(codigoActor, codigoGrupo);
        List<Asistencia> registros = asistenciaServicio.consultarGrupo(codigoActor, grupo.getCodigo());
        return informe("GRUPO", grupo.getCodigo(), grupo.getNombre(), registros);
    }

    @Transactional(readOnly = true)
    public InformeAsistencia porAsignatura(String codigoActor, String codigoAsignatura) {
        Asignatura asignatura = asignaturaServicio.buscar(codigoActor, codigoAsignatura);
        List<Asistencia> registros = asistenciaServicio.consultarAsignatura(codigoActor, asignatura.getCodigo());
        return informe("ASIGNATURA", asignatura.getCodigo(), asignatura.getNombre(), registros);
    }

    @Transactional(readOnly = true)
    public InformeAsistencia porEstudiante(String codigoActor, String codigoEstudiante) {
        List<RegistroAsistenciaResumen> registros = asistenciaServicio
                .consultarHistorialEstudiante(codigoActor, codigoEstudiante);
        Estudiante estudiante = estudiantes.findFirstByCodigoIgnoreCase(
                Validaciones.codigo(codigoEstudiante, "El código del estudiante"))
                .orElseThrow(() -> new ReglaNegocioException("El estudiante no existe."));
        ResumenAsistencia resumen = ResumenAsistencia.calcularEstados(
                registros.stream().map(RegistroAsistenciaResumen::estado).toList());
        return new InformeAsistencia("ESTUDIANTE", estudiante.getCodigo(), estudiante.getNombreCompleto(),
                resumen, registros);
    }

    private InformeAsistencia informe(String tipo, String codigo, String nombre,
                                      List<Asistencia> asistencias) {
        List<RegistroAsistenciaResumen> vistas = asistencias.stream().map(a ->
                new RegistroAsistenciaResumen(a.getCodigo(), a.getEstudiante().getCodigo(),
                        a.getEstudiante().getNombreCompleto(), a.getSesion().getCodigo(),
                        a.getSesion().getAsignatura().getNombre(), a.getSesion().getGrupo().getNombre(),
                        a.getFecha(), a.getEstado(), a.getObservacion())).toList();
        return new InformeAsistencia(tipo, codigo, nombre,
                ResumenAsistencia.calcular(asistencias), vistas);
    }
}
