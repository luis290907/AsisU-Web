package co.edu.asisu.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import co.edu.asisu.model.Asignatura;

public interface AsignaturaRepository extends JpaRepository<Asignatura, String> {
    java.util.Optional<Asignatura> findFirstByCodigoIgnoreCase(String codigo);
    boolean existsByCodigoIgnoreCase(String codigo);
    List<Asignatura> findByDocente_CodigoDocenteIgnoreCase(String codigoDocente);
}
