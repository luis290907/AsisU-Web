package co.edu.asisu.service;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import co.edu.asisu.model.Administrador;
import co.edu.asisu.model.Docente;
import co.edu.asisu.model.Estudiante;
import co.edu.asisu.model.Usuario;
import co.edu.asisu.repository.UsuarioRepository;

/**
 * Resuelve identidad y rol a partir del usuario persistido, nunca de un rol recibido del cliente.
 * Los codigoActor de los servicios deben venir de la sesión/principal autenticado del servidor;
 * los controladores no deben tomarlos de parámetros del formulario, URL o JSON.
 */
@Component
@Transactional(readOnly = true)
public class AccesoServicio {
    private final UsuarioRepository usuarios;

    public AccesoServicio(UsuarioRepository usuarios) { this.usuarios = usuarios; }

    Usuario usuario(String codigo) {
        String id = Validaciones.codigo(codigo, "El código de usuario");
        return usuarios.findFirstByCodigoIgnoreCase(id)
                .orElseThrow(() -> new ReglaNegocioException("El usuario no existe."));
    }

    public Usuario usuarioActivo(String codigo) {
        Usuario usuario = usuario(codigo);
        if (!usuario.isEstado()) throw new ReglaNegocioException("La cuenta está desactivada.");
        return usuario;
    }

    public Administrador administrador(String codigo) {
        Usuario usuario = usuarioActivo(codigo);
        if (!(usuario instanceof Administrador administrador)) {
            throw new ReglaNegocioException("Esta operación requiere rol administrador.");
        }
        return administrador;
    }

    public Docente docente(String codigo) {
        Usuario usuario = usuarioActivo(codigo);
        if (!(usuario instanceof Docente docente)) {
            throw new ReglaNegocioException("Esta operación requiere rol docente.");
        }
        return docente;
    }

    public Estudiante estudiante(String codigo) {
        Usuario usuario = usuarioActivo(codigo);
        if (!(usuario instanceof Estudiante estudiante)) {
            throw new ReglaNegocioException("Esta operación requiere rol estudiante.");
        }
        return estudiante;
    }

    public void puedeGestionarDocente(Usuario actor, Docente propietario) {
        if (actor instanceof Administrador) return;
        if (!(actor instanceof Docente docente)
                || !docente.getCodigoDocente().equalsIgnoreCase(propietario.getCodigoDocente())) {
            throw new ReglaNegocioException("No tiene permiso para acceder a información de otro docente.");
        }
    }

    public void puedeGestionarEstudiante(Usuario actor, Estudiante propietario) {
        if (actor instanceof Administrador) return;
        if (!(actor instanceof Estudiante estudiante)
                || !estudiante.getCodigo().equalsIgnoreCase(propietario.getCodigo())) {
            throw new ReglaNegocioException("No tiene permiso para acceder a información de otro estudiante.");
        }
    }

    public void exigirAdministradorODocentePropietario(Usuario actor, Docente propietario) {
        if (!(actor instanceof Administrador) && !(actor instanceof Docente)) {
            throw new ReglaNegocioException("El rol estudiante no puede realizar esta operación.");
        }
        puedeGestionarDocente(actor, propietario);
    }
}
