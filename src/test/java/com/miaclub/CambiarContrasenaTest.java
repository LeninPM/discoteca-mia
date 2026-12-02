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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba el CUS Cambiar Contraseña siguiendo su DAS v6. */
@SpringBootTest
@AutoConfigureMockMvc
class CambiarContrasenaTest {

    @Autowired MockMvc mvc;
    @Autowired IUsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;

    private final String actual = UUID.randomUUID().toString();
    private final String nueva = UUID.randomUUID().toString();   // 36 caracteres
    private Usuario enSesion;

    @BeforeEach
    void preparar() {
        usuarios.deleteAll();
        Usuario u = new Usuario();
        u.setNombres("Ana");
        u.setCorreo("ana@miaclub.test");
        u.setContrasena(encoder.encode(actual));
        u.setRol("Cajero");
        enSesion = usuarios.save(u);
    }

    private MockHttpServletRequestBuilder cambio(String actualIngresada, String nuevaIngresada, String confirmar) {
        return post("/usuarios/cambiar-contrasena").sessionAttr("usuario", enSesion)
                .param("contrasenaActual", actualIngresada).param("nuevaContrasena", nuevaIngresada)
                .param("confirmarContrasena", confirmar);
    }

    private boolean claveGuardadaEs(String clave) {
        return encoder.matches(clave, usuarios.findById(enSesion.getIdUsuario()).orElseThrow().getContrasena());
    }

    @Test
    void camposVacios() throws Exception {
        mvc.perform(post("/usuarios/cambiar-contrasena").sessionAttr("usuario", enSesion))
                .andExpect(content().string(containsString("Complete todos los campos")));
    }

    @Test
    void contrasenaActualIncorrecta() throws Exception {
        mvc.perform(cambio("equivocada", nueva, nueva))
                .andExpect(flash().attribute("error", "La contraseña actual es incorrecta"));
        assertThat(claveGuardadaEs(actual)).isTrue();
    }

    @Test
    void nuevasNoCoinciden() throws Exception {
        mvc.perform(cambio(actual, nueva, nueva + "x"))
                .andExpect(flash().attribute("error", "Las contraseñas nuevas no coinciden"));
    }

    @Test
    void menosDe12Caracteres() throws Exception {
        mvc.perform(cambio(actual, "corta123", "corta123"))
                .andExpect(flash().attribute("error", "La contraseña debe tener al menos 12 caracteres"));
        assertThat(claveGuardadaEs(actual)).isTrue();
    }

    @Test
    void cambioCorrecto() throws Exception {
        mvc.perform(cambio(actual, nueva, nueva))
                .andExpect(redirectedUrl("/usuarios/cambiar-contrasena"))
                .andExpect(flash().attribute("ok", "Contraseña actualizada correctamente"));
        assertThat(claveGuardadaEs(nueva)).isTrue();
    }
}
