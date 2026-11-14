package co.edu.asisu.service;

import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import co.edu.asisu.model.Administrador;
import co.edu.asisu.model.Docente;
import co.edu.asisu.model.Estudiante;
import co.edu.asisu.model.Usuario;
import co.edu.asisu.repository.AdministradorRepository;
import co.edu.asisu.repository.DocenteRepository;
import co.edu.asisu.repository.EstudianteRepository;
import co.edu.asisu.repository.UsuarioRepository;

@Service
public class UsuarioServicio {
    private final UsuarioRepository usuarios;
    private final EstudianteRepository estudiantes;
    private final DocenteRepository docentes;
    private final AdministradorRepository administradores;
    private final PasswordEncoder passwordEncoder;
    private final AccesoServicio acceso;

    public UsuarioServicio(UsuarioRepository usuarios, EstudianteRepository estudiantes,
            DocenteRepository docentes, AdministradorRepository administradores,
            PasswordEncoder passwordEncoder, AccesoServicio acceso) {
        this.usuarios = usuarios;
        this.estudiantes = estudiantes;
        this.docentes = docentes;
        this.administradores = administradores;
        this.passwordEncoder = passwordEncoder;
        this.acceso = acceso;
    }

    @Transactional
    public UsuarioResumen registrarEstudiante(String codigoActor, String codigo, String nombres,
            String apellidos, String correo, String contrasena, String programa,
            String semestre, String codigoPrograma) {
        acceso.administrador(codigoActor);
        validarCodigoYCorreo(codigo, correo);
        Validaciones.contrasena(contrasena);
        Estudiante estudiante = new Estudiante(Validaciones.codigo(codigo, "El código"),
                Validaciones.obligatorio(nombres, "Los nombres", 100),
                Validaciones.obligatorio(apellidos, "Los apellidos", 100), Validaciones.correo(correo),
                passwordEncoder.encode(contrasena),
                Validaciones.obligatorio(programa, "El programa académico", 150),
                Validaciones.obligatorio(semestre, "El semestre", 30),
                Validaciones.codigo(codigoPrograma, "El código de programa"));
        return UsuarioResumen.desde(estudiantes.save(estudiante));
    }

    @Transactional
    public UsuarioResumen registrarDocente(String codigoActor, String codigo, String nombres,
            String apellidos, String correo, String contrasena, String codigoDocente,
            String profesion, String departamento) {
        acceso.administrador(codigoActor);
        validarCodigoYCorreo(codigo, correo);
        Validaciones.contrasena(contrasena);
        String codigoDocenteLimpio = Validaciones.codigo(codigoDocente, "El código docente");
        if (docentes.existsByCodigoDocenteIgnoreCase(codigoDocenteLimpio)) {
            throw new ReglaNegocioException("El código docente ya está registrado.");
        }
        Docente docente = new Docente(Validaciones.codigo(codigo, "El código"),
                Validaciones.obligatorio(nombres, "Los nombres", 100),
                Validaciones.obligatorio(apellidos, "Los apellidos", 100), Validaciones.correo(correo),
                passwordEncoder.encode(contrasena), codigoDocenteLimpio,
                Validaciones.obligatorio(profesion, "La profesión", 120),
                Validaciones.obligatorio(departamento, "El departamento", 120));
        return UsuarioResumen.desde(docentes.save(docente));
    }

    @Transactional
    public UsuarioResumen registrarAdministrador(String codigoActor, String codigo, String nombres,
            String apellidos, String correo, String contrasena, String codigoAdministrador,
            String nivelAcceso) {
        acceso.administrador(codigoActor);
        validarCodigoYCorreo(codigo, correo);
        Validaciones.contrasena(contrasena);
        String codigoAdmin = Validaciones.codigo(codigoAdministrador, "El código administrador");
        if (administradores.existsByCodigoAdministradorIgnoreCase(codigoAdmin)) {
            throw new ReglaNegocioException("El código administrador ya está registrado.");
        }
        Administrador administrador = new Administrador(Validaciones.codigo(codigo, "El código"),
                Validaciones.obligatorio(nombres, "Los nombres", 100),
                Validaciones.obligatorio(apellidos, "Los apellidos", 100), Validaciones.correo(correo),
                passwordEncoder.encode(contrasena), codigoAdmin,
                Validaciones.obligatorio(nivelAcceso, "El nivel de acceso", 30));
        return UsuarioResumen.desde(administradores.save(administrador));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResumen> consultarUsuarios(String codigoActor) {
        acceso.administrador(codigoActor);
        return usuarios.findAll().stream().map(UsuarioResumen::desde).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResumen buscarUsuario(String codigoActor, String codigoBuscado) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        String id = Validaciones.codigo(codigoBuscado, "El código buscado");
        Usuario encontrado = usuarios.findFirstByCodigoIgnoreCase(id)
                .orElseThrow(() -> new ReglaNegocioException("El usuario no existe."));
        if (!(actor instanceof Administrador)
                && !actor.getCodigo().equalsIgnoreCase(encontrado.getCodigo())) {
            throw new ReglaNegocioException("Solo puede consultar sus propios datos.");
        }
        return UsuarioResumen.desde(encontrado);
    }

    @Transactional
    public UsuarioResumen editarDatosBasicos(String codigoActor, String codigoObjetivo,
            String nombres, String apellidos, String correo) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        Usuario objetivo = acceso.usuario(codigoObjetivo);
        if (!(actor instanceof Administrador)
                && !actor.getCodigo().equalsIgnoreCase(objetivo.getCodigo())) {
            throw new ReglaNegocioException("No puede editar la información de otro usuario.");
        }
        String correoLimpio = Validaciones.correo(correo);
        usuarios.findByCorreoIgnoreCase(correoLimpio).ifPresent(otro -> {
            if (!otro.getCodigo().equalsIgnoreCase(objetivo.getCodigo())) {
                throw new ReglaNegocioException("El correo ya está registrado.");
            }
        });
        objetivo.setNombres(Validaciones.obligatorio(nombres, "Los nombres", 100));
        objetivo.setApellidos(Validaciones.obligatorio(apellidos, "Los apellidos", 100));
        objetivo.setCorreo(correoLimpio);
        return UsuarioResumen.desde(usuarios.save(objetivo));
    }

    @Transactional
    public UsuarioResumen editarPerfilEstudiante(String codigoActor, String codigoObjetivo,
            String programa, String semestre, String codigoPrograma) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        Estudiante objetivo = estudiantes.findFirstByCodigoIgnoreCase(Validaciones.codigo(codigoObjetivo, "El código"))
                .orElseThrow(() -> new ReglaNegocioException("El estudiante no existe."));
        if (!(actor instanceof Administrador)
                && !actor.getCodigo().equalsIgnoreCase(objetivo.getCodigo())) {
            throw new ReglaNegocioException("No puede editar el perfil de otro estudiante.");
        }
        objetivo.setProgramaAcademico(Validaciones.obligatorio(programa, "El programa académico", 150));
        objetivo.setSemestre(Validaciones.obligatorio(semestre, "El semestre", 30));
        objetivo.setCodigoPrograma(Validaciones.codigo(codigoPrograma, "El código de programa"));
        return UsuarioResumen.desde(estudiantes.save(objetivo));
    }

    @Transactional
    public UsuarioResumen editarPerfilDocente(String codigoActor, String codigoObjetivo,
            String profesion, String departamento) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        Docente objetivo = docentes.findFirstByCodigoIgnoreCase(Validaciones.codigo(codigoObjetivo, "El código"))
                .orElseThrow(() -> new ReglaNegocioException("El docente no existe."));
        if (!(actor instanceof Administrador)
                && !actor.getCodigo().equalsIgnoreCase(objetivo.getCodigo())) {
            throw new ReglaNegocioException("No puede editar el perfil de otro docente.");
        }
        objetivo.setProfesion(Validaciones.obligatorio(profesion, "La profesión", 120));
        objetivo.setDepartamento(Validaciones.obligatorio(departamento, "El departamento", 120));
        return UsuarioResumen.desde(docentes.save(objetivo));
    }

    @Transactional
    public UsuarioResumen editarPerfilAdministrador(String codigoActor, String codigoObjetivo,
            String nivelAcceso) {
        acceso.administrador(codigoActor);
        Administrador objetivo = administradores.findFirstByCodigoIgnoreCase(Validaciones.codigo(codigoObjetivo, "El código"))
                .orElseThrow(() -> new ReglaNegocioException("El administrador no existe."));
        objetivo.setNivelAcceso(Validaciones.obligatorio(nivelAcceso, "El nivel de acceso", 30));
        return UsuarioResumen.desde(administradores.save(objetivo));
    }

    @Transactional
    public void cambiarEstadoCuenta(String codigoActor, String codigoObjetivo, boolean activo) {
        acceso.administrador(codigoActor);
        Usuario objetivo = acceso.usuario(codigoObjetivo);
        if (!activo && objetivo instanceof Administrador
                && objetivo.getCodigo().equalsIgnoreCase(codigoActor)) {
            throw new ReglaNegocioException("No puede desactivar su propia cuenta administradora.");
        }
        objetivo.setEstado(activo);
        usuarios.save(objetivo);
    }

    @Transactional
    public void cambiarContrasenaPropia(String codigoActor, String contrasenaActual,
                                        String contrasenaNueva) {
        Usuario usuario = acceso.usuarioActivo(codigoActor);
        if (!usuario.verificarContrasena(contrasenaActual, passwordEncoder)) {
            throw new ReglaNegocioException("La contraseña actual es incorrecta.");
        }
        Validaciones.contrasena(contrasenaNueva);
        usuario.actualizarPasswordHash(passwordEncoder.encode(contrasenaNueva));
        usuarios.save(usuario);
    }

    private void validarCodigoYCorreo(String codigo, String correo) {
        String id = Validaciones.codigo(codigo, "El código");
        String mail = Validaciones.correo(correo);
        if (usuarios.existsByCodigoIgnoreCase(id)) throw new ReglaNegocioException("El código ya está registrado.");
        if (usuarios.existsByCorreoIgnoreCase(mail)) throw new ReglaNegocioException("El correo ya está registrado.");
    }
}
