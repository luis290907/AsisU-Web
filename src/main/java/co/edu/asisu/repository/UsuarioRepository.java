package co.edu.asisu.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import co.edu.asisu.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, String> {
    java.util.Optional<Usuario> findFirstByCodigoIgnoreCase(String codigo);
    boolean existsByCodigoIgnoreCase(String codigo);
    Optional<Usuario> findByCorreoIgnoreCase(String correo);
    boolean existsByCorreoIgnoreCase(String correo);
}
