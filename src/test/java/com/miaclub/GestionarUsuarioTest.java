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

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba el CUS Gestionar Usuario siguiendo su DAS v6. */
@SpringBootTest
@AutoConfigureMockMvc
class GestionarUsuarioTest {

    @Autowired MockMvc mvc;
    @Autowired IUsuarioRepository usuarios;

    private final Usuario admin = new Usuario();
    private Usuario luis;

    @BeforeEach
    void preparar() {
        usuarios.deleteAll();
        admin.setNombres("Admin");
        admin.setCorreo("admin@miaclub.test");
        admin.setRol("Administrador de Sistemas");
        Usuario u = new Usuario();
        u.setNombres("Luis");
        u.setDni("12345678");
        u.setCorreo("luis@miaclub.test");
        u.setEstado("Activo");
        luis = usuarios.save(u);
        Usuario otro = new Usuario();
        otro.setNombres("Rosa");
        otro.setDni("11112222");
        otro.setCorreo("rosa@miaclub.test");
        usuarios.save(otro);
    }

    private MockHttpServletRequestBuilder actualizar(String dni, String correo) {
        return post("/usuarios/gestion").sessionAttr("usuario", admin)
                .param("idUsuario", luis.getIdUsuario().toString()).param("nombres", "Luis")
                .param("dni", dni).param("correo", correo).param("estado", "Suspendido").param("rol", "Cajero");
    }

    @Test
    void muestraLaGrillaYElUsuarioSeleccionado() throws Exception {
        mvc.perform(get("/usuarios/gestion").param("id", luis.getIdUsuario().toString()).sessionAttr("usuario", admin))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("rosa@miaclub.test")))
                .andExpect(content().string(containsString("Actualizar")));
    }

    @Test
    void soloElAdministradorDeSistemasEntra() throws Exception {
        Usuario cajero = new Usuario();
        cajero.setRol("Cajero");
        mvc.perform(get("/usuarios/gestion").sessionAttr("usuario", cajero)).andExpect(redirectedUrl("/panel"));
    }

    @Test
    void camposVacios() throws Exception {
        mvc.perform(post("/usuarios/gestion").sessionAttr("usuario", admin)
                        .param("idUsuario", luis.getIdUsuario().toString()))   // usuario elegido, campos borrados
                .andExpect(content().string(containsString("Complete todos los campos")));
    }

    @Test
    void formatoDeDniOCorreoInvalido() throws Exception {
        mvc.perform(actualizar("123", "luis@miaclub.test"))
                .andExpect(flash().attribute("error", "Los datos no son válidos"));
        mvc.perform(actualizar("12345678", "sin-arroba"))
                .andExpect(flash().attribute("error", "Los datos no son válidos"));
    }

    @Test
    void correoDeOtroUsuarioNoSeAcepta() throws Exception {
        mvc.perform(actualizar("12345678", "rosa@miaclub.test"))
                .andExpect(flash().attribute("error", "El usuario ya se encuentra registrado"));
    }

    @Test
    void elAdministradorNoPuedeQuitarseElRolNiSuspenderse() throws Exception {
        Usuario yo = new Usuario();
        yo.setNombres("Admin");
        yo.setDni("99998888");
        yo.setCorreo("admin@miaclub.test");
        yo.setEstado("Activo");
        yo.setRol("Administrador de Sistemas");
        yo = usuarios.save(yo);
        for (String[] cambio : new String[][]{{"Activo", "Cajero"}, {"Suspendido", "Administrador de Sistemas"}}) {
            mvc.perform(post("/usuarios/gestion").sessionAttr("usuario", admin)
                            .param("idUsuario", yo.getIdUsuario().toString()).param("nombres", "Admin")
                            .param("dni", "99998888").param("correo", "admin@miaclub.test")
                            .param("estado", cambio[0]).param("rol", cambio[1]))
                    .andExpect(flash().attribute("error", "No puede cambiar su propio rol ni suspender su propia cuenta"));
        }
        Usuario guardado = usuarios.findById(yo.getIdUsuario()).orElseThrow();
        assertThat(guardado.getRol()).isEqualTo("Administrador de Sistemas");
        assertThat(guardado.getEstado()).isEqualTo("Activo");
        // sí puede corregir sus otros datos
        mvc.perform(post("/usuarios/gestion").sessionAttr("usuario", admin)
                        .param("idUsuario", yo.getIdUsuario().toString()).param("nombres", "Administrador")
                        .param("dni", "99998888").param("correo", "admin@miaclub.test")
                        .param("estado", "Activo").param("rol", "Administrador de Sistemas"))
                .andExpect(flash().attribute("ok", "Usuario actualizado correctamente"));
    }

    @Autowired com.miaclub.model.repository.IPromotorRepository promotores;

    @Test
    void asignarRolPromotorCreaElPromotor() throws Exception {
        promotores.deleteAll();
        mvc.perform(post("/usuarios/gestion").sessionAttr("usuario", admin)
                        .param("idUsuario", luis.getIdUsuario().toString()).param("nombres", "Luis")
                        .param("dni", "12345678").param("correo", "luis@miaclub.test")
                        .param("estado", "Activo").param("rol", "Promotor"))
                .andExpect(flash().attributeExists("ok"));
        assertThat(promotores.existsByIdUsuario(luis.getIdUsuario())).isTrue();
    }

    @Test
    void actualizaDatosRolYEstado() throws Exception {
        mvc.perform(actualizar("12345678", "luis@miaclub.test"))
                .andExpect(flash().attribute("ok", "Usuario actualizado correctamente"));
        Usuario u = usuarios.findById(luis.getIdUsuario()).orElseThrow();
        assertThat(u.getRol()).isEqualTo("Cajero");
        assertThat(u.getEstado()).isEqualTo("Suspendido");
    }
}
