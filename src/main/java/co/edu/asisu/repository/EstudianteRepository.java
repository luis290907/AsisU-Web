package co.edu.asisu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import co.edu.asisu.model.Estudiante;

public interface EstudianteRepository extends JpaRepository<Estudiante, String> {
    java.util.Optional<Estudiante> findFirstByCodigoIgnoreCase(String codigo);
}
