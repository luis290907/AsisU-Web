package co.edu.asisu.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import co.edu.asisu.model.Docente;

public interface DocenteRepository extends JpaRepository<Docente, String> {
    java.util.Optional<Docente> findFirstByCodigoIgnoreCase(String codigo);
    Optional<Docente> findByCodigoDocenteIgnoreCase(String codigoDocente);
    boolean existsByCodigoDocenteIgnoreCase(String codigoDocente);
}
