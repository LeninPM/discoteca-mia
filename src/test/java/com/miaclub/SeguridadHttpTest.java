package com.miaclub;

import com.miaclub.model.entity.Usuario;
import com.miaclub.model.repository.IUsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verifica la capa real de Spring Security (CSRF y autorización por actor). */
@SpringBootTest(properties = "miaclub.security.enabled=true")
@AutoConfigureMockMvc
class SeguridadHttpTest {

    @Autowired MockMvc mvc;
    @Autowired IUsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;

    private Usuario cliente;
    private Usuario seguridad;
    private Usuario encargado;

    @BeforeEach
    void preparar() {
        usuarios.deleteAll();
        cliente = crear("cliente-seguridad@miaclub.test", Usuario.CLIENTE);
        seguridad = crear("seguridad-http@miaclub.test", "Seguridad");
        encargado = crear("reservas-http@miaclub.test", "Encargado de Reservas");
    }

    @Test
    void landingEsPublica() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    void clienteNoPuedeAccederAlControlDeAforo() throws Exception {
        mvc.perform(get("/acceso/ingreso").session(session(cliente))).andExpect(status().isForbidden());
    }

    @Test
    void personalDeSeguridadPuedeAccederAlControlDeAforo() throws Exception {
        mvc.perform(get("/acceso/ingreso").session(session(seguridad))).andExpect(status().isOk());
    }


    @Test
    void soloEncargadoDeReservasPuedeAdministrarEstadoDeBoxesYMesas() throws Exception {
        mvc.perform(get("/reservas/estado-mesa").session(session(cliente))).andExpect(status().isForbidden());
        mvc.perform(get("/reservas/estado-mesa").session(session(seguridad))).andExpect(status().isForbidden());
        mvc.perform(get("/reservas/estado-mesa").session(session(encargado))).andExpect(status().isOk());
    }

    @Test
    void logoutRequiereTokenCsrf() throws Exception {
        mvc.perform(post("/logout").session(session(seguridad))).andExpect(status().isForbidden());
        mvc.perform(post("/logout").session(session(seguridad)).with(csrf())).andExpect(status().is3xxRedirection());
    }

    private Usuario crear(String correo, String rol) {
        Usuario u = new Usuario();
        u.setNombres("Usuario de prueba");
        u.setDni(correo.startsWith("cliente") ? "70000001" : (correo.startsWith("seguridad") ? "70000002" : "70000003"));
        u.setCorreo(correo);
        u.setContrasena(encoder.encode("ClavePruebaSegura2026"));
        u.setEstado("Activo");
        u.setRol(rol);
        return usuarios.save(u);
    }

    private MockHttpSession session(Usuario u) {
        MockHttpSession session = new MockHttpSession();
        Usuario seguro = new Usuario();
        seguro.setIdUsuario(u.getIdUsuario());
        seguro.setNombres(u.getNombres());
        seguro.setCorreo(u.getCorreo());
        seguro.setRol(u.getRol());
        seguro.setEstado(u.getEstado());
        session.setAttribute("usuario", seguro);
        return session;
    }
}
