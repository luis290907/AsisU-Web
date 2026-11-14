package co.edu.asisu.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "usuarios")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Usuario {

    @jakarta.persistence.Id
    @NotBlank
    @Size(max = 40)
    @Column(name = "codigo", nullable = false, length = 40)
    private String codigo;

    @NotBlank
    @Size(max = 100)
    @Column(name = "nombres", nullable = false, length = 100)
    private String nombres;

    @NotBlank
    @Size(max = 100)
    @Column(name = "apellidos", nullable = false, length = 100)
    private String apellidos;

    @NotBlank
    @Email
    @Size(max = 254)
    @Column(name = "correo", nullable = false, unique = true, length = 254)
    private String correo;

    // Este campo debe recibir exclusivamente el resultado de un PasswordEncoder.
    @NotBlank
    @Size(max = 100)
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "estado", nullable = false)
    private boolean estado = true;

    @Column(name = "correo_verificado", nullable = false)
    private boolean correoVerificado;

    @Column(name = "autenticador_vinculado", nullable = false)
    private boolean autenticadorVinculado;

    protected Usuario() { }

    protected Usuario(String codigo, String nombres, String apellidos, String correo,
                      String passwordHash) {
        this.codigo = codigo;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.correo = correo;
        this.passwordHash = validarHashBcrypt(passwordHash);
    }

    public String getCodigo() { return codigo; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public String getCorreo() { return correo; }
    public boolean isEstado() { return estado; }
    public boolean isCorreoVerificado() { return correoVerificado; }
    public boolean isAutenticadorVinculado() { return autenticadorVinculado; }
    public String getNombreCompleto() { return nombres + " " + apellidos; }

    public void actualizarPasswordHash(String passwordHash) {
        this.passwordHash = validarHashBcrypt(passwordHash);
    }
    public boolean verificarContrasena(String contrasena,
            org.springframework.security.crypto.password.PasswordEncoder encoder) {
        return contrasena != null && encoder.matches(contrasena, passwordHash);
    }
    public org.springframework.security.core.userdetails.UserDetails detallesAutenticacion(String autoridad) {
        return org.springframework.security.core.userdetails.User.withUsername(codigo)
                .password(passwordHash)
                .authorities("ROLE_" + autoridad)
                .disabled(!estado)
                .build();
    }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public void setCorreo(String correo) { this.correo = correo; this.correoVerificado = false; }
    public void setEstado(boolean estado) { this.estado = estado; }
    public void setCorreoVerificado(boolean correoVerificado) { this.correoVerificado = correoVerificado; }
    public void setAutenticadorVinculado(boolean autenticadorVinculado) {
        this.autenticadorVinculado = autenticadorVinculado;
    }

    private String validarHashBcrypt(String hash) {
        if (hash == null || !hash.matches("^\\$2[aby]\\$[0-9]{2}\\$.*")) {
            throw new IllegalArgumentException("La contraseña debe almacenarse como un hash BCrypt.");
        }
        return hash;
    }
}
