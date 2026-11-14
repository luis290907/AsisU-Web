package co.edu.asisu.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import co.edu.asisu.model.Inscripcion;

public interface InscripcionRepository extends JpaRepository<Inscripcion, String> {
    java.util.Optional<Inscripcion> findFirstByCodigoIgnoreCase(String codigo);
    boolean existsByCodigoIgnoreCase(String codigo);
    boolean existsByEstudiante_CodigoIgnoreCaseAndGrupo_CodigoIgnoreCase(
            String codigoEstudiante, String codigoGrupo);
    List<Inscripcion> findByEstudiante_CodigoIgnoreCase(String codigoEstudiante);
    List<Inscripcion> findByGrupo_CodigoIgnoreCase(String codigoGrupo);
    List<Inscripcion> findByGrupo_Asignatura_Docente_CodigoDocenteIgnoreCase(String codigoDocente);
}
