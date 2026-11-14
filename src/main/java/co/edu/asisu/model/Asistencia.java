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
@Table(name = "asistencias", uniqueConstraints = {
        @UniqueConstraint(name = "uq_asistencias_estudiante_sesion",
                columnNames = {"estudiante_codigo", "sesion_codigo"})
})
public class Asistencia {

    @Id @NotBlank @Size(max = 40)
    @Column(name = "codigo", nullable = false, length = 40)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estudiante_codigo", nullable = false)
    private Estudiante estudiante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sesion_codigo", nullable = false)
    private Sesion sesion;

    // Clave redundante para permitir que PostgreSQL garantice que el estudiante
    // tiene inscripcion en el mismo grupo al que pertenece la sesion.
    @NotBlank @Size(max = 40)
    @Column(name = "grupo_codigo", nullable = false, length = 40)
    private String grupoCodigo;

    @NotNull
    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @NotBlank @Size(max = 20)
    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "Pendiente";

    @Size(max = 1000)
    @Column(name = "observacion", length = 1000)
    private String observacion = "Sin observaciones";

    protected Asistencia() { }

    public Asistencia(String codigo, Estudiante estudiante, Sesion sesion,
                      LocalDate fecha, String estado) {
        this.codigo = codigo;
        this.estudiante = estudiante;
        this.sesion = sesion;
        this.grupoCodigo = sesion.getGrupo().getCodigo();
        this.fecha = fecha;
        this.estado = estado == null ? "Pendiente" : estado;
    }

    public String getCodigo() { return codigo; }
    public Estudiante getEstudiante() { return estudiante; }
    public Sesion getSesion() { return sesion; }
    public String getGrupoCodigo() { return grupoCodigo; }
    public LocalDate getFecha() { return fecha; }
    public String getEstado() { return estado; }
    public String getObservacion() { return observacion; }
    public void setEstado(String estado) { this.estado = estado; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}
