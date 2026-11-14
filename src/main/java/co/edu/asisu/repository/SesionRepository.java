package co.edu.asisu.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import co.edu.asisu.model.Sesion;

public interface SesionRepository extends JpaRepository<Sesion, String> {
    java.util.Optional<Sesion> findFirstByCodigoIgnoreCase(String codigo);
    boolean existsByCodigoIgnoreCase(String codigo);
    List<Sesion> findByGrupo_CodigoIgnoreCase(String codigoGrupo);
    List<Sesion> findByAsignatura_CodigoIgnoreCase(String codigoAsignatura);
    List<Sesion> findByAsignatura_Docente_CodigoDocenteIgnoreCase(String codigoDocente);
}
