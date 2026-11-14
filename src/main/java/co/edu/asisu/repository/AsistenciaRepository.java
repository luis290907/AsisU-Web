package co.edu.asisu.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import co.edu.asisu.model.Asistencia;

public interface AsistenciaRepository extends JpaRepository<Asistencia, String> {
    java.util.Optional<Asistencia> findFirstByCodigoIgnoreCase(String codigo);
    boolean existsByCodigoIgnoreCase(String codigo);
    boolean existsByEstudiante_CodigoIgnoreCaseAndSesion_CodigoIgnoreCase(
            String codigoEstudiante, String codigoSesion);
    List<Asistencia> findBySesion_CodigoIgnoreCase(String codigoSesion);
    List<Asistencia> findByEstudiante_CodigoIgnoreCase(String codigoEstudiante);
    List<Asistencia> findBySesion_Grupo_CodigoIgnoreCase(String codigoGrupo);
    List<Asistencia> findBySesion_Asignatura_CodigoIgnoreCase(String codigoAsignatura);
    List<Asistencia> findBySesion_Asignatura_Docente_CodigoDocenteIgnoreCase(String codigoDocente);
}
