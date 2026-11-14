package co.edu.asisu.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "grupos", uniqueConstraints = {
        @UniqueConstraint(name = "uq_grupos_codigo_asignatura", columnNames = {"codigo", "asignatura_codigo"})
})
public class Grupo {

    @Id @NotBlank @Size(max = 40)
    @Column(name = "codigo", nullable = false, length = 40)
    private String codigo;

    @NotBlank @Size(max = 120)
    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @NotBlank @Size(max = 150)
    @Column(name = "horario", nullable = false, length = 150)
    private String horario;

    // El docente propietario se obtiene por asignatura.docente.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asignatura_codigo", nullable = false)
    private Asignatura asignatura;

    @Column(name = "estado", nullable = false)
    private boolean estado = true;

    protected Grupo() { }

    public Grupo(String codigo, String nombre, String horario, Asignatura asignatura) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.horario = horario;
        this.asignatura = asignatura;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getHorario() { return horario; }
    public Asignatura getAsignatura() { return asignatura; }
    public Docente getDocente() { return asignatura.getDocente(); }
    public boolean isEstado() { return estado; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setHorario(String horario) { this.horario = horario; }
    public void setEstado(boolean estado) { this.estado = estado; }
}
