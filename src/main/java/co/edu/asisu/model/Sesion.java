package co.edu.asisu.model;

import java.time.LocalDate;
import java.time.LocalTime;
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
@Table(name = "sesiones", uniqueConstraints = {
        @UniqueConstraint(name = "uq_sesiones_codigo_grupo", columnNames = {"codigo", "grupo_codigo"}),
        @UniqueConstraint(name = "uq_sesiones_codigo_grupo_fecha",
                columnNames = {"codigo", "grupo_codigo", "fecha"})
})
public class Sesion {

    @Id @NotBlank @Size(max = 40)
    @Column(name = "codigo", nullable = false, length = 40)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asignatura_codigo", nullable = false)
    private Asignatura asignatura;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "grupo_codigo", nullable = false)
    private Grupo grupo;

    @NotNull
    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @NotNull
    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @NotNull
    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @NotBlank @Size(max = 300)
    @Column(name = "tema", nullable = false, length = 300)
    private String tema;

    @NotBlank @Size(max = 20)
    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "Programada";

    protected Sesion() { }

    public Sesion(String codigo, Asignatura asignatura, Grupo grupo, LocalDate fecha,
                  LocalTime horaInicio, LocalTime horaFin, String tema) {
        this.codigo = codigo;
        this.asignatura = asignatura;
        this.grupo = grupo;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.tema = tema;
    }

    public String getCodigo() { return codigo; }
    public Asignatura getAsignatura() { return asignatura; }
    public Grupo getGrupo() { return grupo; }
    public Docente getDocente() { return asignatura.getDocente(); }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public String getTema() { return tema; }
    public String getEstado() { return estado; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }
    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }
    public void setTema(String tema) { this.tema = tema; }
    public void setEstado(String estado) { this.estado = estado; }
}
