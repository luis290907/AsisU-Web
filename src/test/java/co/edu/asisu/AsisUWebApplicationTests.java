package co.edu.asisu;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import co.edu.asisu.model.Administrador;
import co.edu.asisu.model.Asignatura;
import co.edu.asisu.model.Docente;
import co.edu.asisu.model.Estudiante;
import co.edu.asisu.model.Grupo;
import co.edu.asisu.model.Inscripcion;
import co.edu.asisu.repository.AsignaturaRepository;
import co.edu.asisu.repository.AdministradorRepository;
import co.edu.asisu.repository.DocenteRepository;
import co.edu.asisu.repository.EstudianteRepository;
import co.edu.asisu.repository.GrupoRepository;
import co.edu.asisu.repository.InscripcionRepository;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@AutoConfigureMockMvc
class AsisUWebApplicationTests {

    @Autowired private MockMvc mvc;
    @Autowired private PasswordEncoder encoder;
    @Autowired private EstudianteRepository estudiantes;
    @Autowired private AdministradorRepository administradores;
    @Autowired private DocenteRepository docentes;
    @Autowired private AsignaturaRepository asignaturas;
    @Autowired private GrupoRepository grupos;
    @Autowired private InscripcionRepository inscripciones;

    @Test
    void paginasProtegidasExigenAutenticacionYRol() throws Exception {
        mvc.perform(get("/panel/administrador")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/panel/administrador").with(user("D-1").roles("DOCENTE")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/panel/administrador").with(user("A-1").roles("ADMINISTRADOR")))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/admin"));
    }

    @Test
    void csrfEsObligatorioEnOperacionesPost() throws Exception {
        mvc.perform(post("/logout").with(user("E-1").roles("ESTUDIANTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void autenticacionBcryptYPanelAdministradorFuncionan() throws Exception {
        Administrador admin = crearAdministrador("ADM-" + UUID.randomUUID().toString().substring(0, 8));
        MvcResult login = mvc.perform(post("/login").with(csrf())
                        .param("codigo", admin.getCodigo()).param("contrasena", "ClaveSegura1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/panel/administrador"))
                .andReturn();

        mvc.perform(get("/admin").session((org.springframework.mock.web.MockHttpSession) login.getRequest().getSession(false)))
                .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Panel del administrador")));

        mvc.perform(post("/logout").session((org.springframework.mock.web.MockHttpSession) login.getRequest().getSession(false))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void formularioNoPuedeCambiarInscripcionDeOtroEstudianteManipulandoCodigoActor() throws Exception {
        String sufijo = UUID.randomUUID().toString().substring(0, 8);
        Estudiante titular = crearEstudiante("TIT-" + sufijo);
        Estudiante actor = crearEstudiante("ACT-" + sufijo);
        Docente docente = docentes.save(new Docente("USR-D-" + sufijo, "Docente", "Prueba",
                "docente-" + sufijo + "@example.edu", encoder.encode("ClaveSegura1"),
                "D-" + sufijo, "Profesor", "Ciencias"));
        Asignatura asignatura = asignaturas.save(new Asignatura("ASI-" + sufijo,
                "Materia prueba", "DescripciÃ³n", docente));
        Grupo grupo = grupos.save(new Grupo("GR-" + sufijo, "Grupo prueba", "Lunes 08:00", asignatura));
        Inscripcion inscripcion = inscripciones.save(new Inscripcion("INS-" + sufijo, titular,
                asignatura, grupo, LocalDate.now(), "Prueba automatizada"));

        mvc.perform(post("/estudiante/inscripciones/{codigo}/cancelar", inscripcion.getCodigo())
                        .with(user(actor.getCodigo()).roles("ESTUDIANTE")).with(csrf())
                        .param("codigoActor", titular.getCodigo()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/estudiante#asignaturas"))
                .andExpect(flash().attributeExists("mensajeError"));

        org.junit.jupiter.api.Assertions.assertEquals("Activa",
                inscripciones.findFirstByCodigoIgnoreCase(inscripcion.getCodigo()).orElseThrow().getEstado());
    }

    @Test
    void loginYRutasDePanelSeRenderizanSinFilasIniciales() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());

        Estudiante estudiante = crearEstudiante("VIEW-E-" + UUID.randomUUID().toString().substring(0, 8));
        mvc.perform(get("/estudiante").with(user(estudiante.getCodigo()).roles("ESTUDIANTE")))
                .andExpect(status().isOk());

        Docente docente = docentes.save(new Docente("VIEW-D-" + UUID.randomUUID().toString().substring(0, 8),
                "Docente", "Vista", "view-doc-" + UUID.randomUUID().toString().substring(0, 8) + "@example.edu",
                encoder.encode("ClaveSegura1"), "VIEW-C-" + UUID.randomUUID().toString().substring(0, 8),
                "Docente", "Facultad"));
        mvc.perform(get("/docente").with(user(docente.getCodigo()).roles("DOCENTE")))
                .andExpect(status().isOk());
    }

    @Test
    void panelAdministradorSeRenderizaSinDatosAcademicos() throws Exception {
        Administrador admin = crearAdministrador("VIEW-A-" + UUID.randomUUID().toString().substring(0, 8));
        mvc.perform(get("/admin").with(user(admin.getCodigo()).roles("ADMINISTRADOR")))
                .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Asignaturas y grupos")));
    }

    private Estudiante crearEstudiante(String codigo) {
        return estudiantes.save(new Estudiante(codigo, "Nombre", "Prueba", codigo.toLowerCase()
                + "@example.edu", encoder.encode("ClaveSegura1"), "IngenierÃ­a", "1", "ING"));
    }

    private Administrador crearAdministrador(String codigo) {
        String sufijo = UUID.randomUUID().toString().substring(0, 8);
        return administradores.save(new Administrador(codigo, "AdministraciÃ³n", "Prueba",
                "admin-" + sufijo + "@example.edu", encoder.encode("ClaveSegura1"),
                "ADM-C-" + sufijo, "1"));
    }
}

