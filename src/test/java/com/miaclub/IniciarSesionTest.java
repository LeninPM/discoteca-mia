package com.miaclub;

import com.miaclub.model.entity.Usuario;
import com.miaclub.model.repository.ILogAuditoriaRepository;
import com.miaclub.model.repository.IUsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba el CUS Iniciar Sesión siguiendo su DAS (modelo v6) y el menú según el rol. */
@SpringBootTest
@AutoConfigureMockMvc
class IniciarSesionTest {

    @Autowired MockMvc mvc;
    @Autowired IUsuarioRepository usuarios;
    @Autowired ILogAuditoriaRepository logs;
    @Autowired PasswordEncoder encoder;

    // Clave de prueba generada en cada ejecución: no se guarda ninguna clave en el código
    private final String clave = UUID.randomUUID().toString();

    @BeforeEach
    void prepararUsuario() {
        logs.deleteAll();
        usuarios.deleteAll();
        Usuario u = new Usuario();
        u.setNombres("Ana");
        u.setApellidos("Prueba");
        u.setCorreo("ana@miaclub.test");
        u.setContrasena(encoder.encode(clave));
        u.setEstado("Activo");
        u.setRol("Encargado de Reservas");
        usuarios.save(u);
    }

    @Test
    void muestraElFormulario() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Iniciar sesión")))
                .andExpect(content().string(containsString("Correo")))
                .andExpect(content().string(containsString("Contraseña")));
    }

    @Test
    void camposVaciosMuestranMensaje() throws Exception {
        mvc.perform(post("/personal"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Complete los campos obligatorios")))
                .andExpect(request().sessionAttributeDoesNotExist("usuario"));
    }

    @Test
    void laContrasenaNoVuelveEnLaPagina() throws Exception {
        mvc.perform(post("/personal").param("contrasena", clave))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(clave))));
    }

    @Test
    void contrasenaIncorrectaMuestraCredencialesIncorrectas() throws Exception {
        mvc.perform(post("/personal").param("correo", "ana@miaclub.test").param("contrasena", "otra-clave"))
                .andExpect(redirectedUrl("/personal"))
                .andExpect(flash().attribute("error", "Credenciales incorrectas"))
                .andExpect(request().sessionAttributeDoesNotExist("usuario"));
        assertThat(logs.count()).isZero();
    }

    @Test
    void correoNoRegistradoMuestraElMismoMensaje() throws Exception {
        mvc.perform(post("/personal").param("correo", "nadie@miaclub.test").param("contrasena", clave))
                .andExpect(redirectedUrl("/personal"))
                .andExpect(flash().attribute("error", "Credenciales incorrectas"));
    }

    @Test
    void credencialesCorrectasAbrenSesionYQuedaEnElLog() throws Exception {
        MockHttpSession sesion = new MockHttpSession();
        mvc.perform(post("/personal").session(sesion).param("correo", "ana@miaclub.test").param("contrasena", clave))
                .andExpect(redirectedUrl("/panel"))
                .andExpect(flash().attribute("ok", "Bienvenido usuario"));

        Usuario enSesion = (Usuario) sesion.getAttribute("usuario");
        assertThat(enSesion.getRol()).isEqualTo("Encargado de Reservas");
        assertThat(enSesion.getContrasena()).isNull();          // la sesión no guarda la contraseña
        assertThat(logs.findAll()).singleElement().satisfies(l -> {
            assertThat(l.getOperacion()).isEqualTo("Iniciar Sesión");
            assertThat(l.getUsuario()).isEqualTo("ana@miaclub.test");
        });
    }

    @Test
    void usuarioSuspendidoNoEntra() throws Exception {
        Usuario u = usuarios.findByCorreo("ana@miaclub.test").orElseThrow();
        u.setEstado("Suspendido");
        usuarios.save(u);
        mvc.perform(post("/personal").param("correo", "ana@miaclub.test").param("contrasena", clave))
                .andExpect(redirectedUrl("/personal"))
                .andExpect(flash().attribute("error", "El usuario está suspendido"))
                .andExpect(request().sessionAttributeDoesNotExist("usuario"));
        // con la contraseña equivocada no se revela que está suspendido
        mvc.perform(post("/personal").param("correo", "ana@miaclub.test").param("contrasena", "otra-clave"))
                .andExpect(flash().attribute("error", "Credenciales incorrectas"));
    }

    @Test
    void laContrasenaSeGuardaCifrada() {
        String guardada = usuarios.findByCorreo("ana@miaclub.test").orElseThrow().getContrasena();
        assertThat(guardada).isNotEqualTo(clave).startsWith("$2");
    }

    @Test
    void sinSesionVuelveAlLogin() throws Exception {
        mvc.perform(get("/reservas/abono")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    void menuPrincipalSegunElRol() throws Exception {
        mvc.perform(get("/panel").sessionAttr("usuario", conRol("Encargado de Reservas")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Registrar abono")))
                .andExpect(content().string(containsString("Ana (Encargado de Reservas)")));
        mvc.perform(get("/panel").sessionAttr("usuario", conRol("Bartender")))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Registrar abono"))));
    }

    @Test
    void unRolSinPermisoNoEntraALaPantalla() throws Exception {
        mvc.perform(get("/reservas/abono").sessionAttr("usuario", conRol("Bartender")))
                .andExpect(redirectedUrl("/panel"))
                .andExpect(flash().attribute("error", "No tiene permiso para esta opción"));
    }

    @Test
    void cerrarSesionTerminaLaSesion() throws Exception {
        MockHttpSession sesion = new MockHttpSession();
        sesion.setAttribute("usuario", conRol("Bartender"));
        mvc.perform(post("/logout").session(sesion)).andExpect(redirectedUrl("/"));
        assertThat(sesion.isInvalid()).isTrue();
    }

    private Usuario conRol(String rol) {
        Usuario u = new Usuario();
        u.setNombres("Ana");
        u.setCorreo("ana@miaclub.test");
        u.setRol(rol);
        return u;
    }
}
