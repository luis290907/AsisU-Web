package co.edu.asisu.service;

import co.edu.asisu.model.Administrador;
import co.edu.asisu.model.Docente;
import co.edu.asisu.model.Estudiante;
import co.edu.asisu.model.Usuario;

/** Proyección segura para aplicación/interfaz: nunca incluye el hash de contraseña. */
public record UsuarioResumen(
        String codigo,
        String nombres,
        String apellidos,
        String correo,
        RolUsuario rol,
        boolean activo,
        boolean correoVerificado,
        String codigoRol,
        String datoAcademicoA,
        String datoAcademicoB,
        String datoAcademicoC) {

    public static UsuarioResumen desde(Usuario usuario) {
        if (usuario instanceof Estudiante estudiante) {
            return new UsuarioResumen(usuario.getCodigo(), usuario.getNombres(), usuario.getApellidos(),
                    usuario.getCorreo(), RolUsuario.ESTUDIANTE, usuario.isEstado(),
                    usuario.isCorreoVerificado(), estudiante.getCodigoPrograma(),
                    estudiante.getProgramaAcademico(), estudiante.getSemestre(), null);
        }
        if (usuario instanceof Docente docente) {
            return new UsuarioResumen(usuario.getCodigo(), usuario.getNombres(), usuario.getApellidos(),
                    usuario.getCorreo(), RolUsuario.DOCENTE, usuario.isEstado(),
                    usuario.isCorreoVerificado(), docente.getCodigoDocente(),
                    docente.getProfesion(), docente.getDepartamento(), null);
        }
        if (usuario instanceof Administrador administrador) {
            return new UsuarioResumen(usuario.getCodigo(), usuario.getNombres(), usuario.getApellidos(),
                    usuario.getCorreo(), RolUsuario.ADMINISTRADOR, usuario.isEstado(),
                    usuario.isCorreoVerificado(), administrador.getCodigoAdministrador(),
                    administrador.getNivelAcceso(), null, null);
        }
        throw new ReglaNegocioException("Tipo de usuario no reconocido.");
    }
}
