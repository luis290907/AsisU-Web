package co.edu.asisu.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import co.edu.asisu.model.Usuario;
import co.edu.asisu.repository.UsuarioRepository;

@Service
public class AutenticacionServicio {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    public AutenticacionServicio(UsuarioRepository usuarios, PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public UsuarioResumen iniciarSesion(String codigo, String contrasena) {
        String id = Validaciones.codigo(codigo, "El código de usuario");
        if (contrasena == null || contrasena.isBlank()) {
            throw new ReglaNegocioException("Debe ingresar la contraseña.");
        }
        Usuario usuario = usuarios.findFirstByCodigoIgnoreCase(id)
                .orElseThrow(() -> new ReglaNegocioException("Credenciales incorrectas."));
        if (!usuario.isEstado()) throw new ReglaNegocioException("La cuenta está desactivada.");
        if (!usuario.verificarContrasena(contrasena, passwordEncoder)) {
            throw new ReglaNegocioException("Credenciales incorrectas.");
        }
        return UsuarioResumen.desde(usuario);
    }

    @Transactional(readOnly = true)
    public UserDetails cargarDetalles(String codigo) {
        String id = Validaciones.codigo(codigo, "El código de usuario");
        Usuario usuario = usuarios.findFirstByCodigoIgnoreCase(id)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales incorrectas."));
        if (usuario instanceof co.edu.asisu.model.Administrador) {
            return usuario.detallesAutenticacion("ADMINISTRADOR");
        }
        if (usuario instanceof co.edu.asisu.model.Docente) {
            return usuario.detallesAutenticacion("DOCENTE");
        }
        if (usuario instanceof co.edu.asisu.model.Estudiante) {
            return usuario.detallesAutenticacion("ESTUDIANTE");
        }
        throw new UsernameNotFoundException("Tipo de usuario no reconocido.");
    }
}
