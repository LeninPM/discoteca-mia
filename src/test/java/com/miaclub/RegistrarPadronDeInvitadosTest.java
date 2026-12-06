package com.miaclub;

import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.Promotor;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;

import static com.miaclub.ReservasDatosPrueba.evento;
import static com.miaclub.ReservasDatosPrueba.promotor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba el CUS Registrar Padrón de Invitados siguiendo su DAS v6 (cupo de 2 para probarlo). */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "miaclub.padron.cupo-por-promotor=2")
class RegistrarPadronDeInvitadosTest {

    @Autowired MockMvc mvc;
    @Autowired IRegistroInvitadosRepository invitados;
    @Autowired IPromotorRepository promotores;
    @Autowired IEventoTematicoRepository eventos;

    EventoTematico evento;
    final Usuario usuarioPromotor = new Usuario();
    final LocalDate adulto = LocalDate.now().minusYears(25);

    @BeforeEach
    void preparar() {
        invitados.deleteAll();
        promotores.deleteAll();
        eventos.deleteAll();
        evento = eventos.save(evento("Noche de Salsa"));
        usuarioPromotor.setIdUsuario(900L);
        usuarioPromotor.setCorreo("promo@miaclub.test");
        usuarioPromotor.setRol("Promotor");
        Promotor p = promotor("Daniela");
        p.setIdUsuario(900L);
        promotores.save(p);
    }

    MockHttpServletRequestBuilder invitado(String dni, LocalDate nacimiento) {
        return post("/campanas/padron").sessionAttr("usuario", usuarioPromotor)
                .param("idEvento", evento.getIdEvento().toString()).param("nombreCompleto", "Carlos Pérez")
                .param("dni", dni).param("fechaNacimiento", nacimiento.toString());
    }

    @Test
    void camposVacios() throws Exception {
        mvc.perform(post("/campanas/padron").sessionAttr("usuario", usuarioPromotor))
                .andExpect(content().string(containsString("Complete todos los campos")));
    }

    @Test
    void dniSinOchoDigitos() throws Exception {
        mvc.perform(invitado("1234", adulto)).andExpect(flash().attribute("error", "El DNI debe tener 8 dígitos"));
    }

    @Test
    void menorDeEdad() throws Exception {
        mvc.perform(invitado("12345678", LocalDate.now().minusYears(17)))
                .andExpect(flash().attribute("error", "El invitado debe ser mayor de edad"));
    }

    @Test
    void yaEstaEnElPadron() throws Exception {
        mvc.perform(invitado("12345678", adulto)).andExpect(flash().attribute("ok", "Invitado registrado correctamente"));
        mvc.perform(invitado("12345678", adulto)).andExpect(flash().attribute("error", "El invitado ya está en el padrón"));
    }

    @Test
    void superaElCupo() throws Exception {
        mvc.perform(invitado("11111111", adulto)).andExpect(flash().attributeExists("ok"));
        mvc.perform(invitado("22222222", adulto)).andExpect(flash().attributeExists("ok"));
        mvc.perform(invitado("33333333", adulto)).andExpect(flash().attribute("error", "Superó el cupo de invitados"));
        assertThat(invitados.count()).isEqualTo(2);
    }

    @Test
    void soloLoUsaUnPromotor() throws Exception {
        Usuario cajero = new Usuario();
        cajero.setRol("Cajero");
        mvc.perform(post("/campanas/padron").sessionAttr("usuario", cajero)).andExpect(redirectedUrl("/panel"));
    }
}
