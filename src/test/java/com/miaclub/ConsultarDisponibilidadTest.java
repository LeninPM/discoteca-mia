package com.miaclub;

import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.MesaBox;
import com.miaclub.model.entity.ReservaBox;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IMesaBoxRepository;
import com.miaclub.model.repository.IReservaBoxRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static com.miaclub.ReservasDatosPrueba.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba el CUS Consultar Disponibilidad de Boxes y Mesas siguiendo su DAS v6. */
@SpringBootTest
@AutoConfigureMockMvc
class ConsultarDisponibilidadTest {

    @Autowired MockMvc mvc;
    @Autowired IReservaBoxRepository reservas;
    @Autowired IMesaBoxRepository mesas;
    @Autowired IEventoTematicoRepository eventos;

    private EventoTematico evento;
    private MesaBox libre;
    private MesaBox reservada;

    @BeforeEach
    void preparar() {
        reservas.deleteAll();
        mesas.deleteAll();
        eventos.deleteAll();
        evento = eventos.save(evento("Noche de Salsa"));
        libre = mesas.save(mesa(4, "Disponible"));
        libre.setUbicacion("Terraza");
        libre = mesas.save(libre);
        reservada = mesas.save(mesa(6, "Reservada"));
        ReservaBox r = new ReservaBox();
        r.setIdEvento(evento.getIdEvento());
        r.setIdMesaBox(reservada.getIdMesaBox());
        reservas.save(r);
    }

    @Test
    void sinEvento() throws Exception {
        mvc.perform(post("/reservas/disponibilidad").sessionAttr("usuario", encargado()))
                .andExpect(content().string(containsString("Seleccione un evento")));
    }

    @Test
    void muestraSoloLasLibresDelEvento() throws Exception {
        mvc.perform(post("/reservas/disponibilidad").sessionAttr("usuario", encargado())
                        .param("idEvento", evento.getIdEvento().toString()))
                .andExpect(content().string(containsString("Terraza")))
                .andExpect(content().string(not(containsString(">Reservada<"))));
    }

    @Test
    void sinDisponibilidad() throws Exception {
        libre.setEstado("Mantenimiento");
        mesas.save(libre);
        mvc.perform(post("/reservas/disponibilidad").sessionAttr("usuario", encargado())
                        .param("idEvento", evento.getIdEvento().toString()))
                .andExpect(flash().attribute("error", "No hay disponibilidad para el evento"));
    }
}
