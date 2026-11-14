package co.edu.asisu.model;

import java.time.LocalDate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "inscripciones", uniqueConstraints = {
        @UniqueConstraint(name = "uq_inscripciones_estudiante_grupo",
                columnNames = {"estudiante_codigo", "grupo_codigo"})
})
public class Inscripcion {

    @Id @NotBlank @Size(max = 40)
    @Column(name = "codigo", nullable = false, length = 40)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estudiante_codigo", nullable = false)
    private Estudiante estudiante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asignatura_codigo", nullable = false)
    private Asignatura asignatura;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "grupo_codigo", nullable = false)
    private Grupo grupo;

    @NotNull
    @Column(name = "fecha_inscripcion", nullable = false)
    private LocalDate fechaInscripcion;

    @NotBlank @Size(max = 60)
    @Column(name = "metodo_inscripcion", nullable = false, length = 60)
    private String metodoInscripcion;

    @NotBlank @Size(max = 20)
    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "Activa";

    protected Inscripcion() { }

    public Inscripcion(String codigo, Estudiante estudiante, Asignatura asignatura,
                       Grupo grupo, LocalDate fechaInscripcion, String metodoInscripcion) {
        this.codigo = codigo;
        this.estudiante = estudiante;
        this.asignatura = asignatura;
        this.grupo = grupo;
        this.fechaInscripcion = fechaInscripcion;
        this.metodoInscripcion = metodoInscripcion;
    }

    public String getCodigo() { return codigo; }
    public Estudiante getEstudiante() { return estudiante; }
    public Asignatura getAsignatura() { return asignatura; }
    public Grupo getGrupo() { return grupo; }
    public LocalDate getFechaInscripcion() { return fechaInscripcion; }
    public String getMetodoInscripcion() { return metodoInscripcion; }
    public String getEstado() { return estado; }
    public void cancelar() { this.estado = "Cancelada"; }
    public void reactivar() { this.estado = "Activa"; }
}
