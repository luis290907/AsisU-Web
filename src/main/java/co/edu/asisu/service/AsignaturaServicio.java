package co.edu.asisu.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import co.edu.asisu.model.Administrador;
import co.edu.asisu.model.Asignatura;
import co.edu.asisu.model.Docente;
import co.edu.asisu.model.Usuario;
import co.edu.asisu.repository.AsignaturaRepository;
import co.edu.asisu.repository.DocenteRepository;

@Service
public class AsignaturaServicio {
    private final AsignaturaRepository asignaturas;
    private final DocenteRepository docentes;
    private final AccesoServicio acceso;

    public AsignaturaServicio(AsignaturaRepository asignaturas, DocenteRepository docentes,
                              AccesoServicio acceso) {
        this.asignaturas = asignaturas;
        this.docentes = docentes;
        this.acceso = acceso;
    }

    @Transactional
    public Asignatura registrar(String codigoActor, String codigo, String nombre,
                                 String descripcion, String codigoDocente) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        Docente propietario;
        if (actor instanceof Docente docenteActor) {
            propietario = docenteActor;
            if (codigoDocente != null && !codigoDocente.isBlank()
                    && !docenteActor.getCodigoDocente().equalsIgnoreCase(codigoDocente.trim())) {
                throw new ReglaNegocioException("Un docente solo puede asignarse sus propias asignaturas.");
            }
        } else if (actor instanceof Administrador) {
            String idDocente = Validaciones.codigo(codigoDocente, "El código del docente");
            propietario = docentes.findByCodigoDocenteIgnoreCase(idDocente)
                    .orElseThrow(() -> new ReglaNegocioException("El docente no existe."));
        } else {
            throw new ReglaNegocioException("Solo un docente o administrador puede crear asignaturas.");
        }
        if (!propietario.isEstado()) throw new ReglaNegocioException("No se puede asignar una asignatura a un docente inactivo.");
        String id = Validaciones.codigo(codigo, "El código de asignatura");
        if (asignaturas.existsByCodigoIgnoreCase(id)) throw new ReglaNegocioException("El código de asignatura ya existe.");
        Asignatura asignatura = new Asignatura(id,
                Validaciones.obligatorio(nombre, "El nombre", 150),
                descripcion == null || descripcion.isBlank() ? null : Validaciones.obligatorio(descripcion, "La descripción", 1000),
                propietario);
        return asignaturas.save(asignatura);
    }

    @Transactional(readOnly = true)
    public List<Asignatura> consultar(String codigoActor) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        if (actor instanceof Administrador) return asignaturas.findAll();
        if (actor instanceof Docente docente) {
            return asignaturas.findByDocente_CodigoDocenteIgnoreCase(docente.getCodigoDocente());
        }
        throw new ReglaNegocioException("Los estudiantes no pueden consultar el catálogo administrativo de asignaturas.");
    }

    @Transactional(readOnly = true)
    public Asignatura buscar(String codigoActor, String codigoAsignatura) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        Asignatura asignatura = obtener(codigoAsignatura);
        acceso.exigirAdministradorODocentePropietario(actor, asignatura.getDocente());
        return asignatura;
    }

    @Transactional
    public Asignatura editar(String codigoActor, String codigoAsignatura, String nombre, String descripcion) {
        Asignatura asignatura = buscar(codigoActor, codigoAsignatura);
        asignatura.setNombre(Validaciones.obligatorio(nombre, "El nombre", 150));
        asignatura.setDescripcion(descripcion == null || descripcion.isBlank()
                ? null : Validaciones.obligatorio(descripcion, "La descripción", 1000));
        return asignaturas.save(asignatura);
    }

    @Transactional
    public Asignatura cambiarEstado(String codigoActor, String codigoAsignatura, boolean activa) {
        Asignatura asignatura = buscar(codigoActor, codigoAsignatura);
        asignatura.setEstado(activa);
        return asignaturas.save(asignatura);
    }

    @Transactional(readOnly = true)
    Asignatura obtener(String codigo) {
        String id = Validaciones.codigo(codigo, "El código de asignatura");
        return asignaturas.findFirstByCodigoIgnoreCase(id)
                .orElseThrow(() -> new ReglaNegocioException("La asignatura no existe."));
    }
}
