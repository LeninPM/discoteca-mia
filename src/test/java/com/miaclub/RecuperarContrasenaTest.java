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

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba el CUS Recuperar Contraseña siguiendo su DAS v6 (envío de correo simulado). */
@SpringBootTest
@AutoConfigureMockMvc
class RecuperarContrasenaTest {

    @Autowired MockMvc mvc;
    @Autowired IUsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;

    private final String nueva = UUID.randomUUID().toString();
    private MockHttpSession sesion;

    @BeforeEach
    void preparar() {
        usuarios.deleteAll();
        Usuario u = new Usuario();
        u.setNombres("Ana");
        u.setCorreo("ana@miaclub.test");
        u.setContrasena(encoder.encode(UUID.randomUUID().toString()));
        usuarios.save(u);
        sesion = new MockHttpSession();
    }

    /** Simula que llegó el correo: se fija un código conocido, como si fuera el enviado. */
    private void codigoEnviado(String codigo, LocalDateTime vence) {
        Usuario u = usuarios.findByCorreo("ana@miaclub.test").orElseThrow();
        u.setCodigoRecuperacion(encoder.encode(codigo));
        u.setCodigoVence(vence);
        usuarios.save(u);
        sesion.setAttribute("correoRecuperacion", "ana@miaclub.test");
    }

    @Test
    void correoVacio() throws Exception {
        mvc.perform(post("/usuarios/recuperar-contrasena"))
                .andExpect(content().string(containsString("Ingrese su correo electrónico")));
    }

    @Test
    void correoNoRegistrado() throws Exception {
        mvc.perform(post("/usuarios/recuperar-contrasena").param("correo", "nadie@miaclub.test"))
                .andExpect(flash().attribute("error", "El correo no está registrado"));
    }

    @Test
    void correoRegistradoGeneraCodigoYPasaAVerificar() throws Exception {
        String codigo = (String) mvc.perform(post("/usuarios/recuperar-contrasena").session(sesion).param("correo", "ana@miaclub.test"))
                .andExpect(redirectedUrl("/usuarios/recuperar-contrasena/verificar"))
                .andExpect(flash().attributeExists("codigoSimulado"))
                .andReturn().getFlashMap().get("codigoSimulado");
        assertThat(codigo).matches("\\d{6}");                       // correo simulado: el código va a la pantalla
        Usuario u = usuarios.findByCorreo("ana@miaclub.test").orElseThrow();
        assertThat(u.getCodigoRecuperacion()).startsWith("$2");   // guardado cifrado
        assertThat(u.getCodigoVence()).isAfter(LocalDateTime.now());
        mvc.perform(get("/usuarios/recuperar-contrasena/verificar").session(sesion))
                .andExpect(content().string(containsString("Verificar código")));
    }

    @Test
    void verificarCamposVacios() throws Exception {
        codigoEnviado("123456", LocalDateTime.now().plusMinutes(10));
        mvc.perform(post("/usuarios/recuperar-contrasena/verificar").session(sesion))
                .andExpect(content().string(containsString("Complete todos los campos")));
    }

    @Test
    void codigoIncorrectoOVencido() throws Exception {
        codigoEnviado("123456", LocalDateTime.now().plusMinutes(10));
        mvc.perform(post("/usuarios/recuperar-contrasena/verificar").session(sesion)
                        .param("codigo", "999999").param("nuevaContrasena", nueva).param("confirmarContrasena", nueva))
                .andExpect(flash().attribute("error", "El código es incorrecto"));
        codigoEnviado("123456", LocalDateTime.now().minusMinutes(1));
        mvc.perform(post("/usuarios/recuperar-contrasena/verificar").session(sesion)
                        .param("codigo", "123456").param("nuevaContrasena", nueva).param("confirmarContrasena", nueva))
                .andExpect(flash().attribute("error", "El código es incorrecto"));
    }

    @Test
    void cincoIntentosFallidosAnulanElCodigo() throws Exception {
        codigoEnviado("123456", LocalDateTime.now().plusMinutes(10));
        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/usuarios/recuperar-contrasena/verificar").session(sesion)
                            .param("codigo", "00000" + i).param("nuevaContrasena", nueva).param("confirmarContrasena", nueva))
                    .andExpect(flash().attribute("error", "El código es incorrecto"));
        }
        assertThat(usuarios.findByCorreo("ana@miaclub.test").orElseThrow().getCodigoRecuperacion()).isNull();
        // aunque ahora se escriba el código correcto, ya no sirve
        mvc.perform(post("/usuarios/recuperar-contrasena/verificar").session(sesion)
                        .param("codigo", "123456").param("nuevaContrasena", nueva).param("confirmarContrasena", nueva))
                .andExpect(flash().attribute("error", "El código es incorrecto"));
    }

    @Test
    void contrasenasNoCoinciden() throws Exception {
        codigoEnviado("123456", LocalDateTime.now().plusMinutes(10));
        mvc.perform(post("/usuarios/recuperar-contrasena/verificar").session(sesion)
                        .param("codigo", "123456").param("nuevaContrasena", nueva).param("confirmarContrasena", "otra"))
                .andExpect(flash().attribute("error", "Las contraseñas no coinciden"));
    }

    @Test
    void restableceYVuelveAlLogin() throws Exception {
        codigoEnviado("123456", LocalDateTime.now().plusMinutes(10));
        mvc.perform(post("/usuarios/recuperar-contrasena/verificar").session(sesion)
                        .param("codigo", "123456").param("nuevaContrasena", nueva).param("confirmarContrasena", nueva))
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attribute("ok", "Contraseña restablecida"));
        Usuario u = usuarios.findByCorreo("ana@miaclub.test").orElseThrow();
        assertThat(encoder.matches(nueva, u.getContrasena())).isTrue();
        assertThat(u.getCodigoRecuperacion()).isNull();          // el código ya no sirve
    }
}
