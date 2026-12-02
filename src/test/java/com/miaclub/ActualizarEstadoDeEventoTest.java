package com.miaclub;

import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.ReservaBox;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IReservaBoxRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static com.miaclub.ReservasDatosPrueba.adminEventos;
import static com.miaclub.ReservasDatosPrueba.evento;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba el CUS Actualizar Estado de Evento siguiendo su DAS v6. */
@SpringBootTest
@AutoConfigureMockMvc
class ActualizarEstadoDeEventoTest {

    @Autowired MockMvc mvc;
    @Autowired IEventoTematicoRepository eventos;
    @Autowired IReservaBoxRepository reservas;
    @Autowired com.miaclub.model.repository.IBoletoAccesoRepository boletos;

    private EventoTematico evento;

    @BeforeEach
    void preparar() {
        reservas.deleteAll();
        eventos.deleteAll();
        evento = eventos.save(evento("Noche de Salsa"));
        ReservaBox r = new ReservaBox();
        r.setIdEvento(evento.getIdEvento());
        r.setEstado("Confirmada");
        reservas.save(r);
        boletos.deleteAll();
        com.miaclub.model.entity.BoletoAcceso b = new com.miaclub.model.entity.BoletoAcceso();
        b.setCodigoQR("EVT-1");
        b.setIdEvento(evento.getIdEvento());
        b.setEstado("Vigente");
        boletos.save(b);
    }

    @Test
    void muestraLaGrillaYElFormulario() throws Exception {
        mvc.perform(get("/eventos/lista").param("id", evento.getIdEvento().toString()).sessionAttr("usuario", adminEventos()))
                .andExpect(content().string(containsString("Noche de Salsa")))
                .andExpect(content().string(containsString("Nuevo estado")));
    }

    @Test
    void sinSeleccion() throws Exception {
        mvc.perform(post("/eventos/lista").sessionAttr("usuario", adminEventos()).param("nuevoEstado", "Cancelado"))
                .andExpect(flash().attribute("error", "Seleccione un evento"));
    }

    @Test
    void nuevoEstadoVacio() throws Exception {
        mvc.perform(post("/eventos/lista").sessionAttr("usuario", adminEventos())
                        .param("idEvento", evento.getIdEvento().toString()))
                .andExpect(content().string(containsString("Debe seleccionar un nuevo estado")));
    }

    @Test
    void cancelarAnulaLasReservas() throws Exception {
        mvc.perform(post("/eventos/lista").sessionAttr("usuario", adminEventos())
                        .param("idEvento", evento.getIdEvento().toString()).param("nuevoEstado", "Cancelado"))
                .andExpect(flash().attribute("ok", "Estado del evento actualizado correctamente"));
        assertThat(eventos.findById(evento.getIdEvento()).orElseThrow().getEstado()).isEqualTo("Cancelado");
        assertThat(reservas.findAll()).allSatisfy(r -> assertThat(r.getEstado()).isEqualTo("Anulada"));
        assertThat(boletos.findAll()).allSatisfy(b -> assertThat(b.getEstado()).isEqualTo("Anulado"));
    }
}
