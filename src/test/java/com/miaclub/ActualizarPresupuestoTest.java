package com.miaclub;

import com.miaclub.model.entity.PresupuestoEvento;
import com.miaclub.model.repository.IPresupuestoEventoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;

import static com.miaclub.ReservasDatosPrueba.adminEventos;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba el CUS Actualizar Presupuesto siguiendo su DAS v6. */
@SpringBootTest
@AutoConfigureMockMvc
class ActualizarPresupuestoTest {

    @Autowired MockMvc mvc;
    @Autowired IPresupuestoEventoRepository presupuestos;

    private PresupuestoEvento presupuesto;

    @BeforeEach
    void preparar() {
        presupuestos.deleteAll();
        PresupuestoEvento p = new PresupuestoEvento();
        p.setIdEvento(1L);
        p.setMontoTotal(new BigDecimal("800"));
        p.setDetalle("Sonido: 500\nLuces: 300");
        p.setEstado("Pendiente");
        presupuesto = presupuestos.save(p);
    }

    private MockHttpServletRequestBuilder cambio(String montoTotal) {
        return post("/eventos/presupuesto/actualizar").sessionAttr("usuario", adminEventos())
                .param("idPresupuesto", presupuesto.getIdPresupuesto().toString())
                .param("conceptos[0].concepto", "Sonido").param("conceptos[0].monto", "600")
                .param("montoTotal", montoTotal);
    }

    @Test
    void cargaLosConceptosGuardados() throws Exception {
        mvc.perform(get("/eventos/presupuesto/actualizar").param("id", presupuesto.getIdPresupuesto().toString())
                        .sessionAttr("usuario", adminEventos()))
                .andExpect(content().string(containsString("value=\"Luces\"")));
    }

    @Test
    void camposVacios() throws Exception {
        mvc.perform(post("/eventos/presupuesto/actualizar").sessionAttr("usuario", adminEventos())
                        .param("idPresupuesto", presupuesto.getIdPresupuesto().toString()))
                .andExpect(content().string(containsString("Complete todos los campos")));
    }

    @Test
    void montosMayoresACero() throws Exception {
        mvc.perform(cambio("0")).andExpect(flash().attribute("error", "Los montos deben ser mayores a cero"));
    }

    @Test
    void presupuestoAprobadoNoSeModifica() throws Exception {
        presupuesto.setEstado("Aprobado");
        presupuestos.save(presupuesto);
        mvc.perform(cambio("600"))
                .andExpect(flash().attribute("error", "El presupuesto ya está aprobado y no se puede modificar"));
    }

    @Test
    void actualiza() throws Exception {
        mvc.perform(cambio("600")).andExpect(flash().attribute("ok", "Presupuesto actualizado correctamente"));
        PresupuestoEvento guardado = presupuestos.findById(presupuesto.getIdPresupuesto()).orElseThrow();
        assertThat(guardado.getMontoTotal()).isEqualByComparingTo("600");
        assertThat(guardado.getDetalle()).isEqualTo("Sonido: 600");
    }
}
