package com.miaclub;

import com.miaclub.model.entity.CampanaPromocional;
import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.repository.ICampanaPromocionalRepository;
import com.miaclub.model.repository.IEventoTematicoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;

import static com.miaclub.ReservasDatosPrueba.adminEventos;
import static com.miaclub.ReservasDatosPrueba.evento;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba los CUS Registrar Campaña Promocional y Actualizar Campaña Promocional siguiendo sus DAS v6. */
@SpringBootTest
@AutoConfigureMockMvc
class CampanaPromocionalTest {

    @Autowired MockMvc mvc;
    @Autowired ICampanaPromocionalRepository campanas;
    @Autowired IEventoTematicoRepository eventos;

    EventoTematico evento;
    final LocalDate hoy = LocalDate.now();

    @BeforeEach
    void preparar() {
        campanas.deleteAll();
        eventos.deleteAll();
        evento = eventos.save(evento("Noche de Salsa"));
    }

    MockHttpServletRequestBuilder registrar(String nombre, LocalDate inicio, LocalDate fin) {
        return post("/campanas/formulario").sessionAttr("usuario", adminEventos())
                .param("nombre", nombre).param("idEvento", evento.getIdEvento().toString())
                .param("fechaInicio", inicio.toString()).param("fechaFin", fin.toString())
                .param("descuento", "15").param("comisionPorPromotor", "5");
    }

    @Nested
    class RegistrarCampanaPromocional {

        @Test
        void camposVacios() throws Exception {
            mvc.perform(post("/campanas/formulario").sessionAttr("usuario", adminEventos()))
                    .andExpect(content().string(containsString("Complete todos los campos")));
        }

        @Test
        void fechaFinNoPosterior() throws Exception {
            mvc.perform(registrar("Verano", hoy, hoy))
                    .andExpect(flash().attribute("error", "La fecha de fin debe ser posterior a la de inicio"));
        }

        @Test
        void mismoNombreEnElEvento() throws Exception {
            mvc.perform(registrar("Verano", hoy, hoy.plusDays(30))).andExpect(flash().attributeExists("ok"));
            mvc.perform(registrar("verano", hoy, hoy.plusDays(30)))
                    .andExpect(flash().attribute("error", "Ya existe una campaña con ese nombre"));
        }

        @Test
        void registra() throws Exception {
            mvc.perform(registrar("Verano", hoy, hoy.plusDays(30)))
                    .andExpect(flash().attribute("ok", "Campaña registrada correctamente"));
            assertThat(campanas.findAll().getFirst().getEstado()).isEqualTo("Activa");
        }
    }

    @Nested
    class ActualizarCampanaPromocional {

        CampanaPromocional guardar(LocalDate fin, String estado) {
            CampanaPromocional c = new CampanaPromocional();
            c.setIdEvento(evento.getIdEvento());
            c.setNombre("Verano");
            c.setFechaInicio(hoy.minusDays(60));
            c.setFechaFin(fin);
            c.setDescuento(BigDecimal.TEN);
            c.setEstado(estado);
            return campanas.save(c);
        }

        MockHttpServletRequestBuilder actualizar(CampanaPromocional c, LocalDate fin) {
            return post("/campanas/formulario/actualizar").sessionAttr("usuario", adminEventos())
                    .param("idCampana", c.getIdCampana().toString()).param("nombre", "Verano 2")
                    .param("fechaInicio", hoy.toString()).param("fechaFin", fin.toString()).param("descuento", "20");
        }

        @Test
        void camposVacios() throws Exception {
            CampanaPromocional c = guardar(hoy.plusDays(10), "Activa");
            mvc.perform(post("/campanas/formulario/actualizar").sessionAttr("usuario", adminEventos())
                            .param("idCampana", c.getIdCampana().toString()))
                    .andExpect(content().string(containsString("Complete todos los campos")));
        }

        @Test
        void fechaFinNoPosterior() throws Exception {
            CampanaPromocional c = guardar(hoy.plusDays(10), "Activa");
            mvc.perform(actualizar(c, hoy.minusDays(1)))
                    .andExpect(flash().attribute("error", "La fecha de fin debe ser posterior a la de inicio"));
        }

        @Test
        void campanaFinalizadaNoSeModifica() throws Exception {
            CampanaPromocional c = guardar(hoy.minusDays(1), "Activa");   // su fecha de fin ya pasó
            mvc.perform(actualizar(c, hoy.plusDays(10)))
                    .andExpect(flash().attribute("error", "La campaña ya finalizó, no se puede modificar"));
        }

        @Test
        void actualiza() throws Exception {
            CampanaPromocional c = guardar(hoy.plusDays(10), "Activa");
            mvc.perform(actualizar(c, hoy.plusDays(40)))
                    .andExpect(flash().attribute("ok", "Campaña actualizada correctamente"));
            assertThat(campanas.findById(c.getIdCampana()).orElseThrow().getNombre()).isEqualTo("Verano 2");
        }
    }
}
