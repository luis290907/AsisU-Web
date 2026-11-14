package co.edu.asisu.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import co.edu.asisu.model.Administrador;
import co.edu.asisu.repository.AdministradorRepository;
import co.edu.asisu.repository.UsuarioRepository;

/** Crea la cuenta administrativa inicial solo con configuración explícita del entorno. */
@Component
@ConditionalOnProperty(name = "asisu.bootstrap-admin.enabled", havingValue = "true", matchIfMissing = true)
public class AdministradorInicializador implements ApplicationRunner {
    private final AdministradorRepository administradores;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final String codigo;
    private final String nombres;
    private final String apellidos;
    private final String correo;
    private final String contrasena;
    private final String codigoAdministrador;
    private final String nivelAcceso;

    public AdministradorInicializador(AdministradorRepository administradores,
            UsuarioRepository usuarios, PasswordEncoder encoder,
            @Value("${asisu.bootstrap-admin.codigo:}") String codigo,
            @Value("${asisu.bootstrap-admin.nombres:}") String nombres,
            @Value("${asisu.bootstrap-admin.apellidos:}") String apellidos,
            @Value("${asisu.bootstrap-admin.correo:}") String correo,
            @Value("${asisu.bootstrap-admin.contrasena:}") String contrasena,
            @Value("${asisu.bootstrap-admin.codigo-admin:}") String codigoAdministrador,
            @Value("${asisu.bootstrap-admin.nivel-acceso:}") String nivelAcceso) {
        this.administradores = administradores;
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.codigo = codigo;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.correo = correo;
        this.contrasena = contrasena;
        this.codigoAdministrador = codigoAdministrador;
        this.nivelAcceso = nivelAcceso;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (administradores.count() > 0) return;
        exigirConfigurado(codigo, "ASISU_BOOTSTRAP_ADMIN_CODIGO");
        exigirConfigurado(nombres, "ASISU_BOOTSTRAP_ADMIN_NOMBRES");
        exigirConfigurado(apellidos, "ASISU_BOOTSTRAP_ADMIN_APELLIDOS");
        exigirConfigurado(correo, "ASISU_BOOTSTRAP_ADMIN_CORREO");
        exigirConfigurado(contrasena, "ASISU_BOOTSTRAP_ADMIN_CONTRASENA");
        exigirConfigurado(codigoAdministrador, "ASISU_BOOTSTRAP_ADMIN_CODIGO_ADMIN");
        exigirConfigurado(nivelAcceso, "ASISU_BOOTSTRAP_ADMIN_NIVEL_ACCESO");
        if (!correo.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalStateException("ASISU_BOOTSTRAP_ADMIN_CORREO no tiene un formato válido.");
        }
        if (contrasena.length() < 8 || contrasena.chars().noneMatch(Character::isLetter)
                || contrasena.chars().noneMatch(Character::isDigit)) {
            throw new IllegalStateException("La contraseña inicial debe tener 8 caracteres, una letra y un número.");
        }
        if (usuarios.existsByCodigoIgnoreCase(codigo.trim())
                || usuarios.existsByCorreoIgnoreCase(correo.trim())
                || administradores.existsByCodigoAdministradorIgnoreCase(codigoAdministrador.trim())) {
            throw new IllegalStateException("Los datos del administrador inicial ya coinciden con otro usuario.");
        }
        Administrador inicial = new Administrador(codigo.trim(), nombres.trim(), apellidos.trim(),
                correo.trim().toLowerCase(java.util.Locale.ROOT), encoder.encode(contrasena),
                codigoAdministrador.trim(), nivelAcceso.trim());
        administradores.save(inicial);
    }

    private void exigirConfigurado(String valor, String variable) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("No hay administradores. Define la variable de entorno "
                    + variable + " y las demás variables ASISU_BOOTSTRAP_ADMIN_* para crear el primero.");
        }
    }
}
