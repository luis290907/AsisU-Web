package co.edu.asisu.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import co.edu.asisu.model.Grupo;

public interface GrupoRepository extends JpaRepository<Grupo, String> {
    java.util.Optional<Grupo> findFirstByCodigoIgnoreCase(String codigo);
    boolean existsByCodigoIgnoreCase(String codigo);
    List<Grupo> findByAsignatura_CodigoIgnoreCase(String codigoAsignatura);
    List<Grupo> findByAsignatura_Docente_CodigoDocenteIgnoreCase(String codigoDocente);
}
