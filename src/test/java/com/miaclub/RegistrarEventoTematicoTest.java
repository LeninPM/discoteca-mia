package com.miaclub;

import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IPresupuestoEventoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;

import static com.miaclub.ReservasDatosPrueba.adminEventos;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba el CUS Registrar Evento Temático siguiendo su DAS v6. */
@SpringBootTest
@AutoConfigureMockMvc
class RegistrarEventoTematicoTest {

    @Autowired MockMvc mvc;
    @Autowired IEventoTematicoRepository eventos;
    @Autowired IPresupuestoEventoRepository presupuestos;

    @BeforeEach
    void limpiar() {
        presupuestos.deleteAll();
        eventos.deleteAll();
    }

    private MockHttpServletRequestBuilder evento(LocalDate fecha) {
        return post("/eventos/registrar").sessionAttr("usuario", adminEventos())
                .param("nombre", "Noche de Salsa").param("tematica", "Salsa")
                .param("fecha", fecha.toString()).param("precioEntrada", "30");
    }

    @Test
    void camposVacios() throws Exception {
        mvc.perform(post("/eventos/registrar").sessionAttr("usuario", adminEventos()))
                .andExpect(content().string(containsString("Complete todos los campos")));
    }

    @Test
    void fechaPasadaNoEsValida() throws Exception {
        mvc.perform(evento(LocalDate.now().minusDays(1)))
                .andExpect(flash().attribute("error", "La fecha del evento no es válida"));
        assertThat(eventos.count()).isZero();
    }

    @Test
    void mismoNombreYFechaYaRegistrado() throws Exception {
        LocalDate fecha = LocalDate.now().plusDays(5);
        mvc.perform(evento(fecha)).andExpect(flash().attributeExists("ok"));
        mvc.perform(evento(fecha)).andExpect(flash().attribute("error", "Evento ya registrado"));
        assertThat(eventos.count()).isEqualTo(1);
    }

    @Test
    void registraYPasaAlEnvioDeInformacion() throws Exception {
        mvc.perform(evento(LocalDate.now().plusDays(5)))
                .andExpect(flash().attribute("ok", "Evento temático registrado correctamente"))
                .andExpect(redirectedUrl("/eventos/envio?idEvento=" + eventos.findAll().getFirst().getIdEvento()));
        assertThat(eventos.findAll().getFirst().getEstado()).isEqualTo("Programado");
    }
}
