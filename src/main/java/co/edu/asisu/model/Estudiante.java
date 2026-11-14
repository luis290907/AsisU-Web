package co.edu.asisu.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "estudiantes")
@PrimaryKeyJoinColumn(name = "codigo")
public class Estudiante extends Usuario {

    @NotBlank @Size(max = 150)
    @Column(name = "programa_academico", nullable = false, length = 150)
    private String programaAcademico;

    @NotBlank @Size(max = 30)
    @Column(name = "semestre", nullable = false, length = 30)
    private String semestre;

    @NotBlank @Size(max = 40)
    @Column(name = "codigo_programa", nullable = false, length = 40)
    private String codigoPrograma;

    protected Estudiante() { }

    public Estudiante(String codigo, String nombres, String apellidos, String correo,
                      String passwordHash, String programaAcademico, String semestre,
                      String codigoPrograma) {
        super(codigo, nombres, apellidos, correo, passwordHash);
        this.programaAcademico = programaAcademico;
        this.semestre = semestre;
        this.codigoPrograma = codigoPrograma;
    }

    public String getProgramaAcademico() { return programaAcademico; }
    public String getSemestre() { return semestre; }
    public String getCodigoPrograma() { return codigoPrograma; }
    public void setProgramaAcademico(String programaAcademico) { this.programaAcademico = programaAcademico; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public void setCodigoPrograma(String codigoPrograma) { this.codigoPrograma = codigoPrograma; }
}
