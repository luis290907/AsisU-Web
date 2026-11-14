package co.edu.asisu.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import co.edu.asisu.model.Administrador;
import co.edu.asisu.model.Asignatura;
import co.edu.asisu.model.Docente;
import co.edu.asisu.model.Grupo;
import co.edu.asisu.model.Usuario;
import co.edu.asisu.repository.GrupoRepository;

@Service
public class GrupoServicio {
    private final GrupoRepository grupos;
    private final AsignaturaServicio asignaturaServicio;
    private final AccesoServicio acceso;

    public GrupoServicio(GrupoRepository grupos, AsignaturaServicio asignaturaServicio,
                         AccesoServicio acceso) {
        this.grupos = grupos;
        this.asignaturaServicio = asignaturaServicio;
        this.acceso = acceso;
    }

    @Transactional
    public Grupo registrar(String codigoActor, String codigoGrupo, String nombre,
                           String horario, String codigoAsignatura) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        if (!(actor instanceof Docente) && !(actor instanceof Administrador)) {
            throw new ReglaNegocioException("Solo un docente o administrador puede crear grupos.");
        }
        Asignatura asignatura = asignaturaServicio.obtener(codigoAsignatura);
        acceso.exigirAdministradorODocentePropietario(actor, asignatura.getDocente());
        if (!asignatura.getDocente().isEstado()) {
            throw new ReglaNegocioException("No se puede crear un grupo para un docente inactivo.");
        }
        String id = Validaciones.codigo(codigoGrupo, "El código del grupo");
        if (grupos.existsByCodigoIgnoreCase(id)) throw new ReglaNegocioException("El código del grupo ya existe.");
        Grupo grupo = new Grupo(id, Validaciones.obligatorio(nombre, "El nombre del grupo", 120),
                Validaciones.obligatorio(horario, "El horario", 150), asignatura);
        return grupos.save(grupo);
    }

    @Transactional(readOnly = true)
    public List<Grupo> consultar(String codigoActor) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        if (actor instanceof Administrador) return grupos.findAll();
        if (actor instanceof Docente docente) {
            return grupos.findByAsignatura_Docente_CodigoDocenteIgnoreCase(docente.getCodigoDocente());
        }
        throw new ReglaNegocioException("Los estudiantes no pueden consultar el catálogo administrativo de grupos.");
    }

    @Transactional(readOnly = true)
    public List<Grupo> consultarDisponiblesParaInscripcion(String codigoActor) {
        acceso.usuarioActivo(codigoActor);
        return grupos.findAll().stream().filter(Grupo::isEstado)
                .filter(g -> g.getAsignatura().isEstado() && g.getAsignatura().getDocente().isEstado())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Grupo> consultarDeAsignatura(String codigoActor, String codigoAsignatura) {
        Asignatura asignatura = asignaturaServicio.buscar(codigoActor, codigoAsignatura);
        return grupos.findByAsignatura_CodigoIgnoreCase(asignatura.getCodigo());
    }

    @Transactional(readOnly = true)
    public Grupo buscar(String codigoActor, String codigoGrupo) {
        Usuario actor = acceso.usuarioActivo(codigoActor);
        Grupo grupo = obtener(codigoGrupo);
        acceso.exigirAdministradorODocentePropietario(actor, grupo.getAsignatura().getDocente());
        return grupo;
    }

    @Transactional
    public Grupo editar(String codigoActor, String codigoGrupo, String nombre, String horario) {
        Grupo grupo = buscar(codigoActor, codigoGrupo);
        grupo.setNombre(Validaciones.obligatorio(nombre, "El nombre del grupo", 120));
        grupo.setHorario(Validaciones.obligatorio(horario, "El horario", 150));
        return grupos.save(grupo);
    }

    @Transactional
    public Grupo cambiarEstado(String codigoActor, String codigoGrupo, boolean activo) {
        Grupo grupo = buscar(codigoActor, codigoGrupo);
        grupo.setEstado(activo);
        return grupos.save(grupo);
    }

    @Transactional(readOnly = true)
    Grupo obtener(String codigo) {
        String id = Validaciones.codigo(codigo, "El código del grupo");
        return grupos.findFirstByCodigoIgnoreCase(id)
                .orElseThrow(() -> new ReglaNegocioException("El grupo no existe."));
    }
}
