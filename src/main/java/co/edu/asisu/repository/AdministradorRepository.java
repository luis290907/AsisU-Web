package co.edu.asisu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import co.edu.asisu.model.Administrador;

public interface AdministradorRepository extends JpaRepository<Administrador, String> {
    java.util.Optional<Administrador> findFirstByCodigoIgnoreCase(String codigo);
    boolean existsByCodigoAdministradorIgnoreCase(String codigoAdministrador);
}
