package com.miaclub;

import com.miaclub.model.entity.CampanaPromocional;
import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.Promotor;
import com.miaclub.model.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static com.miaclub.ReservasDatosPrueba.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Prueba, siguiendo sus DAS v6, los CUS que usan promotores asignados a un evento:
 * Registrar Asignación de Promotores, Consultar Lista de Promotores y Registrar Envío de Información del Evento.
 */
@SpringBootTest
@AutoConfigureMockMvc
class PromotoresTest {

    @Autowired MockMvc mvc;
    @Autowired IEventoTematicoRepository eventos;
    @Autowired IPromotorRepository promotores;
    @Autowired ICampanaPromocionalRepository campanas;
    @Autowired IListadoPromotoresRepository asignaciones;

    EventoTematico evento;
    Promotor daniela;
    Promotor marco;
    CampanaPromocional campana;

    @BeforeEach
    void preparar() {
        asignaciones.deleteAll();
        promotores.deleteAll();
        campanas.deleteAll();
        eventos.deleteAll();
        evento = eventos.save(evento("Noche de Salsa"));
        daniela = promotores.save(promotor("Daniela Ríos"));
        marco = promotores.save(promotor("Marco Salas"));
        campana = campanas.save(campana());
    }

    void asignar(Promotor... lista) throws Exception {
        var r = post("/eventos/asignacion").sessionAttr("usuario", adminEventos())
                .param("idEvento", evento.getIdEvento().toString()).param("idCampana", campana.getIdCampana().toString());
        for (Promotor p : lista) {
            r.param("idPromotores", p.getIdPromotor().toString());
        }
        mvc.perform(r);
    }

    @Nested
    class RegistrarAsignacionDePromotores {

        @Test
        void camposVacios() throws Exception {
            mvc.perform(post("/eventos/asignacion").sessionAttr("usuario", adminEventos())
                            .param("idEvento", evento.getIdEvento().toString()))
                    .andExpect(content().string(containsString("Complete todos los campos")));
        }

        @Test
        void asignaVariosPromotores() throws Exception {
            mvc.perform(post("/eventos/asignacion").sessionAttr("usuario", adminEventos())
                            .param("idEvento", evento.getIdEvento().toString())
                            .param("idCampana", campana.getIdCampana().toString())
                            .param("idPromotores", daniela.getIdPromotor().toString(), marco.getIdPromotor().toString()))
                    .andExpect(flash().attribute("ok", "Promotor asignado correctamente"));
            assertThat(asignaciones.count()).isEqualTo(2);
        }

        @Test
        void promotorYaAsignado() throws Exception {
            asignar(daniela);
            mvc.perform(post("/eventos/asignacion").sessionAttr("usuario", adminEventos())
                            .param("idEvento", evento.getIdEvento().toString())
                            .param("idCampana", campana.getIdCampana().toString())
                            .param("idPromotores", daniela.getIdPromotor().toString(), marco.getIdPromotor().toString()))
                    .andExpect(flash().attribute("error", "El promotor ya está asignado al evento"));
            assertThat(asignaciones.count()).isEqualTo(1);
        }
    }

    @Nested
    class ConsultarListaDePromotores {

        @Test
        void sinEvento() throws Exception {
            mvc.perform(post("/eventos/promotores").sessionAttr("usuario", adminEventos()))
                    .andExpect(content().string(containsString("Seleccione un evento")));
        }

        @Test
        void sinPromotores() throws Exception {
            mvc.perform(post("/eventos/promotores").sessionAttr("usuario", adminEventos())
                            .param("idEvento", evento.getIdEvento().toString()))
                    .andExpect(flash().attribute("error", "No se encontraron promotores"));
        }

        @Test
        void muestraLosAsignadosFiltradosPorNombre() throws Exception {
            asignar(daniela, marco);
            mvc.perform(post("/eventos/promotores").sessionAttr("usuario", adminEventos())
                            .param("idEvento", evento.getIdEvento().toString()).param("promotor", "dani"))
                    .andExpect(content().string(containsString("Daniela Ríos")))
                    .andExpect(content().string(not(containsString("Marco Salas"))));
        }
    }

    @Nested
    class RegistrarEnvioDeInformacionDelEvento {

        void enviar(String promotoresElegidos, String mensajeEsperado, String atributo) throws Exception {
            mvc.perform(post("/eventos/envio").sessionAttr("usuario", adminEventos())
                            .param("idEvento", evento.getIdEvento().toString()).param("promotores", promotoresElegidos)
                            .param("medioEnvio", "WhatsApp").param("mensaje", "Los esperamos el sábado"))
                    .andExpect(flash().attribute(atributo, mensajeEsperado));
        }

        @Test
        void camposVacios() throws Exception {
            mvc.perform(post("/eventos/envio").sessionAttr("usuario", adminEventos())
                            .param("idEvento", evento.getIdEvento().toString()))
                    .andExpect(content().string(containsString("Complete todos los campos")));
        }

        @Test
        void eventoSinPromotoresAsignados() throws Exception {
            enviar("TODOS", "El evento no tiene promotores asignados", "error");
        }

        @Test
        void enviaALosAsignados() throws Exception {
            asignar(daniela);
            enviar("TODOS", "Información enviada correctamente", "ok");
        }
    }
}
