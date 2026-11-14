package co.edu.asisu.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "asignaturas")
public class Asignatura {

    @Id @NotBlank @Size(max = 40)
    @Column(name = "codigo", nullable = false, length = 40)
    private String codigo;

    @NotBlank @Size(max = 150)
    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "descripcion", length = 1000)
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "docente_codigo", referencedColumnName = "codigo_docente", nullable = false)
    private Docente docente;

    @Column(name = "estado", nullable = false)
    private boolean estado = true;

    protected Asignatura() { }

    public Asignatura(String codigo, String nombre, String descripcion, Docente docente) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.docente = docente;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public Docente getDocente() { return docente; }
    public boolean isEstado() { return estado; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public void setEstado(boolean estado) { this.estado = estado; }
}
