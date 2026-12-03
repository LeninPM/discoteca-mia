package com.miaclub;

import com.miaclub.model.entity.Usuario;
import com.miaclub.model.repository.IUsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba el CUS Registrar Usuario siguiendo su DAS v6. */
@SpringBootTest
@AutoConfigureMockMvc
class RegistrarUsuarioTest {

    @Autowired MockMvc mvc;
    @Autowired IUsuarioRepository usuarios;

    private final String clave = UUID.randomUUID().toString();

    @BeforeEach
    void limpiar() {
        usuarios.deleteAll();
    }

    private MockHttpServletRequestBuilder registro(String dni, String correo, String confirmar) {
        return post("/usuarios/registro").param("nombres", "Luis").param("dni", dni).param("correo", correo)
                .param("contrasena", clave).param("confirmarContrasena", confirmar);
    }

    @Test
    void seAbreSinSesion() throws Exception {
        mvc.perform(get("/usuarios/registro")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Registrar usuario")));
    }

    @Test
    void camposVacios() throws Exception {
        mvc.perform(post("/usuarios/registro")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Complete todos los campos")));
        assertThat(usuarios.count()).isZero();
    }

    @Test
    void contrasenasNoCoinciden() throws Exception {
        mvc.perform(registro("12345678", "luis@miaclub.test", "otra"))
                .andExpect(flash().attribute("error", "Las contraseñas no coinciden"));
        assertThat(usuarios.count()).isZero();
    }

    @Test
    void dniOCorreoYaRegistrado() throws Exception {
        mvc.perform(registro("12345678", "luis@miaclub.test", clave)).andExpect(redirectedUrl("/login"));
        mvc.perform(registro("12345678", "otro@miaclub.test", clave))
                .andExpect(flash().attribute("error", "El usuario ya se encuentra registrado"));
        mvc.perform(registro("87654321", "luis@miaclub.test", clave))
                .andExpect(flash().attribute("error", "El usuario ya se encuentra registrado"));
        assertThat(usuarios.count()).isEqualTo(1);
    }

    @Test
    void registroCorrectoComoClienteYClaveCifrada() throws Exception {
        mvc.perform(registro("12345678", "luis@miaclub.test", clave))
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attribute("ok", "Usuario registrado correctamente"));
        Usuario u = usuarios.findByCorreo("luis@miaclub.test").orElseThrow();
        assertThat(u.getRol()).isEqualTo("Usuario");   // cliente: puede reservar (actor Usuario)
        assertThat(u.getEstado()).isEqualTo("Activo");
        assertThat(u.getContrasena()).isNotEqualTo(clave).startsWith("$2");
    }
}
