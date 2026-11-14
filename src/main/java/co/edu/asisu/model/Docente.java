package co.edu.asisu.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "docentes")
public class Docente extends Usuario {

    @NotBlank @Size(max = 40)
    @Column(name = "codigo_docente", nullable = false, unique = true, length = 40)
    private String codigoDocente;

    @NotBlank @Size(max = 120)
    @Column(name = "profesion", nullable = false, length = 120)
    private String profesion;

    @NotBlank @Size(max = 120)
    @Column(name = "departamento", nullable = false, length = 120)
    private String departamento;

    protected Docente() { }

    public Docente(String codigo, String nombres, String apellidos, String correo,
                   String passwordHash, String codigoDocente, String profesion,
                   String departamento) {
        super(codigo, nombres, apellidos, correo, passwordHash);
        this.codigoDocente = codigoDocente;
        this.profesion = profesion;
        this.departamento = departamento;
    }

    public String getCodigoDocente() { return codigoDocente; }
    public String getProfesion() { return profesion; }
    public String getDepartamento() { return departamento; }
    public void setProfesion(String profesion) { this.profesion = profesion; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }
}
