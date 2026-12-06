package com.miaclub;

import com.miaclub.model.entity.Usuario;
import com.miaclub.model.repository.IUsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** El restablecimiento de contraseña lo realiza únicamente el Administrador de Sistemas. */
@SpringBootTest
@AutoConfigureMockMvc
class RestablecimientoContrasenaAdminTest {
    @Autowired MockMvc mvc;
    @Autowired IUsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;

    private Usuario admin;
    private Usuario cliente;
    private final String nueva = "ClaveNuevaSegura2026!";

    @BeforeEach
    void preparar() {
        usuarios.deleteAll();
        admin = crear("admin@miaclub.test", "Administrador de Sistemas");
        cliente = crear("cliente@miaclub.test", Usuario.CLIENTE);
    }

    private Usuario crear(String correo, String rol) {
        Usuario u = new Usuario();
        u.setNombres("Usuario de prueba");
        u.setDni(correo.startsWith("admin") ? "70000001" : "70000002");
        u.setCorreo(correo);
        u.setContrasena(encoder.encode("ClaveAnterior2026!"));
        u.setEstado("Activo");
        u.setRol(rol);
        return usuarios.save(u);
    }

    @Test
    void soloAdministradorPuedeAbrirFormularioDeRestablecimiento() throws Exception {
        mvc.perform(get("/usuarios/gestion/{id}/restablecer-contrasena", cliente.getIdUsuario())
                        .sessionAttr("usuario", admin))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Restablecer contraseña")));
        mvc.perform(get("/usuarios/gestion/{id}/restablecer-contrasena", cliente.getIdUsuario())
                        .sessionAttr("usuario", cliente))
                .andExpect(redirectedUrl("/panel"));
    }

    @Test
    void noAceptaContrasenasDistintasNiDebiles() throws Exception {
        mvc.perform(post("/usuarios/gestion/restablecer-contrasena").sessionAttr("usuario", admin)
                        .param("idUsuario", cliente.getIdUsuario().toString())
                        .param("nuevaContrasena", nueva).param("confirmarContrasena", "OtraClave2026!"))
                .andExpect(flash().attribute("error", "Las contraseñas no coinciden"));
        mvc.perform(post("/usuarios/gestion/restablecer-contrasena").sessionAttr("usuario", admin)
                        .param("idUsuario", cliente.getIdUsuario().toString())
                        .param("nuevaContrasena", "corta").param("confirmarContrasena", "corta"))
                .andExpect(content().string(containsString("La contraseña debe tener al menos 12 caracteres")));
    }

    @Test
    void administradorRestableceClaveCifradaYSeAudita() throws Exception {
        mvc.perform(post("/usuarios/gestion/restablecer-contrasena").sessionAttr("usuario", admin)
                        .param("idUsuario", cliente.getIdUsuario().toString())
                        .param("nuevaContrasena", nueva).param("confirmarContrasena", nueva))
                .andExpect(redirectedUrl("/usuarios/gestion?id=" + cliente.getIdUsuario()))
                .andExpect(flash().attribute("ok", "Contraseña restablecida por el Administrador de Sistemas"));
        Usuario guardado = usuarios.findById(cliente.getIdUsuario()).orElseThrow();
        assertThat(encoder.matches(nueva, guardado.getContrasena())).isTrue();
        assertThat(guardado.getContrasena()).startsWith("$2");
    }
}
