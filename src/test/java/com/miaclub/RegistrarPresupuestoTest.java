package com.miaclub;

import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IPresupuestoEventoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static com.miaclub.ReservasDatosPrueba.adminEventos;
import static com.miaclub.ReservasDatosPrueba.evento;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba el CUS Registrar Presupuesto siguiendo su DAS v6. */
@SpringBootTest
@AutoConfigureMockMvc
class RegistrarPresupuestoTest {

    @Autowired MockMvc mvc;
    @Autowired IEventoTematicoRepository eventos;
    @Autowired IPresupuestoEventoRepository presupuestos;

    private EventoTematico evento;

    @BeforeEach
    void preparar() {
        presupuestos.deleteAll();
        eventos.deleteAll();
        evento = eventos.save(evento("Noche de Salsa"));
    }

    private MockHttpServletRequestBuilder presupuesto(String montoConcepto, String montoTotal) {
        return post("/eventos/presupuesto").sessionAttr("usuario", adminEventos())
                .param("idEvento", evento.getIdEvento().toString())
                .param("conceptos[0].concepto", "Sonido").param("conceptos[0].monto", montoConcepto)
                .param("montoTotal", montoTotal);
    }

    @Test
    void sinConceptoNiMonto() throws Exception {
        mvc.perform(post("/eventos/presupuesto").sessionAttr("usuario", adminEventos()))
                .andExpect(content().string(containsString("Agregue al menos un concepto y el monto")));
        mvc.perform(post("/eventos/presupuesto").sessionAttr("usuario", adminEventos())
                        .param("idEvento", evento.getIdEvento().toString()).param("montoTotal", "500"))
                .andExpect(flash().attribute("error", "Agregue al menos un concepto y el monto"));
    }

    @Test
    void montoNoValido() throws Exception {
        mvc.perform(presupuesto("0", "500")).andExpect(flash().attribute("error", "El monto no es válido"));
        mvc.perform(presupuesto("500", "-1")).andExpect(flash().attribute("error", "El monto no es válido"));
        assertThat(presupuestos.count()).isZero();
    }

    @Test
    void eventoYaTienePresupuesto() throws Exception {
        mvc.perform(presupuesto("500", "500")).andExpect(flash().attributeExists("ok"));
        mvc.perform(presupuesto("300", "300")).andExpect(flash().attribute("error", "El evento ya cuenta con presupuesto"));
        assertThat(presupuestos.count()).isEqualTo(1);
    }

    @Test
    void registraYHabilitaActualizar() throws Exception {
        mvc.perform(presupuesto("500", "500"))
                .andExpect(flash().attribute("ok", "Presupuesto registrado correctamente"))
                .andExpect(flash().attributeExists("presupuestoRegistrado"));
        var guardado = presupuestos.findAll().getFirst();
        assertThat(guardado.getDetalle()).isEqualTo("Sonido: 500");
        assertThat(guardado.getEstado()).isEqualTo("Pendiente");
    }
}
