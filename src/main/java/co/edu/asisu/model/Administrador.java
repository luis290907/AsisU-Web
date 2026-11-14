package co.edu.asisu.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "administradores")
public class Administrador extends Usuario {

    @NotBlank @Size(max = 40)
    @Column(name = "codigo_administrador", nullable = false, unique = true, length = 40)
    private String codigoAdministrador;

    @NotBlank @Size(max = 30)
    @Column(name = "nivel_acceso", nullable = false, length = 30)
    private String nivelAcceso;

    protected Administrador() { }

    public Administrador(String codigo, String nombres, String apellidos, String correo,
                         String passwordHash, String codigoAdministrador, String nivelAcceso) {
        super(codigo, nombres, apellidos, correo, passwordHash);
        this.codigoAdministrador = codigoAdministrador;
        this.nivelAcceso = nivelAcceso;
    }

    public String getCodigoAdministrador() { return codigoAdministrador; }
    public String getNivelAcceso() { return nivelAcceso; }
    public void setCodigoAdministrador(String codigoAdministrador) { this.codigoAdministrador = codigoAdministrador; }
    public void setNivelAcceso(String nivelAcceso) { this.nivelAcceso = nivelAcceso; }
}
