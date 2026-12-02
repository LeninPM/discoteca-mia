package com.miaclub;

import com.miaclub.model.entity.*;
import com.miaclub.model.repository.*;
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
import java.time.LocalDateTime;

import static com.miaclub.ReservasDatosPrueba.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Prueba, siguiendo sus DAS v6, el flujo de comisiones: Consultar Registro de Acceso, Registrar Comisiones,
 * Registrar Liquidación, Actualizar Liquidación y Registrar Pago de Comisión.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ComisionesTest {

    @Autowired MockMvc mvc;
    @Autowired IEventoTematicoRepository eventos;
    @Autowired IPromotorRepository promotores;
    @Autowired ICampanaPromocionalRepository campanas;
    @Autowired IRegistroInvitadosRepository invitados;
    @Autowired IRegistroAccesoRepository accesos;
    @Autowired ILiquidacionComisionRepository liquidaciones;

    EventoTematico evento;
    Promotor daniela;
    Promotor marco;
    final Usuario general = new Usuario();

    @BeforeEach
    void preparar() {
        liquidaciones.deleteAll();
        accesos.deleteAll();
        invitados.deleteAll();
        campanas.deleteAll();
        promotores.deleteAll();
        eventos.deleteAll();
        evento = eventos.save(evento("Noche de Salsa"));
        daniela = promotores.save(promotor("Daniela"));
        marco = promotores.save(promotor("Marco"));
        CampanaPromocional c = campana();
        c.setIdEvento(evento.getIdEvento());
        c.setComisionPorPromotor(new BigDecimal("5.00"));
        campanas.save(c);
        // Daniela: 2 invitados que ingresaron. Marco: ninguno.
        for (String dni : new String[]{"11111111", "22222222"}) {
            RegistroInvitados i = new RegistroInvitados();
            i.setIdEvento(evento.getIdEvento());
            i.setIdPromotor(daniela.getIdPromotor());
            i.setDni(dni);
            i = invitados.save(i);
            RegistroAcceso a = new RegistroAcceso();
            a.setIdEvento(evento.getIdEvento());
            a.setIdInvitado(i.getIdInvitado());
            a.setDni(dni);
            a.setNombreCliente("Cliente " + dni);
            a.setFechaHoraIngreso(LocalDateTime.now());
            accesos.save(a);
        }
        general.setCorreo("general@miaclub.test");
        general.setRol("Administrador General");
    }

    MockHttpServletRequestBuilder conEventoYPromotor(String url, Promotor p) {
        return post(url).sessionAttr("usuario", adminEventos())
                .param("idEvento", evento.getIdEvento().toString()).param("idPromotor", p.getIdPromotor().toString());
    }

    LiquidacionComision liquidacionEn(String estado) {
        LiquidacionComision l = new LiquidacionComision();
        l.setIdEvento(evento.getIdEvento());
        l.setIdPromotor(daniela.getIdPromotor());
        l.setCantidadIngresos(2);
        l.setMontoComision(new BigDecimal("10.00"));
        l.setEstado(estado);
        l.setFechaCalculo(LocalDate.now());
        return liquidaciones.save(l);
    }

    @Nested
    class ConsultarRegistroDeAcceso {

        @Test
        void sinEvento() throws Exception {
            mvc.perform(post("/campanas/registro-acceso").sessionAttr("usuario", adminEventos()))
                    .andExpect(content().string(containsString("Seleccione un evento")));
        }

        @Test
        void sinRegistros() throws Exception {
            mvc.perform(conEventoYPromotor("/campanas/registro-acceso", marco))
                    .andExpect(flash().attribute("error", "No se encontraron registros de acceso"));
        }

        @Test
        void muestraLosIngresosDelPromotor() throws Exception {
            mvc.perform(conEventoYPromotor("/campanas/registro-acceso", daniela))
                    .andExpect(content().string(containsString("Cliente 11111111")))
                    .andExpect(content().string(containsString("Ingresos (2)")));
        }
    }

    @Nested
    class RegistrarComisiones {

        @Test
        void camposVacios() throws Exception {
            mvc.perform(post("/campanas/comisiones").sessionAttr("usuario", adminEventos()))
                    .andExpect(content().string(containsString("Complete todos los campos")));
        }

        @Test
        void promotorSinIngresos() throws Exception {
            mvc.perform(conEventoYPromotor("/campanas/comisiones", marco))
                    .andExpect(flash().attribute("error", "El promotor no tiene ingresos registrados"));
        }

        @Test
        void calculaSegunLosIngresos() throws Exception {
            mvc.perform(conEventoYPromotor("/campanas/comisiones", daniela))
                    .andExpect(flash().attribute("ok", "Comisión registrada correctamente"));
            LiquidacionComision c = liquidaciones.findAll().getFirst();
            assertThat(c.getCantidadIngresos()).isEqualTo(2);
            assertThat(c.getMontoComision()).isEqualByComparingTo("10.00");   // 2 ingresos x S/ 5
            assertThat(c.getEstado()).isEqualTo(LiquidacionComision.POR_LIQUIDAR);
        }
    }

    @Nested
    class RegistrarLiquidacion {

        @Test
        void noHayComisionesPorLiquidar() throws Exception {
            mvc.perform(conEventoYPromotor("/campanas/liquidacion", daniela))
                    .andExpect(flash().attribute("error", "No hay comisiones por liquidar"));
        }

        @Test
        void yaExisteLiquidacion() throws Exception {
            liquidacionEn(LiquidacionComision.PAGADA);
            liquidacionEn(LiquidacionComision.POR_LIQUIDAR);
            mvc.perform(conEventoYPromotor("/campanas/liquidacion", daniela))
                    .andExpect(flash().attribute("error", "Ya existe una liquidación para el promotor"));
        }

        @Test
        void registraLaLiquidacion() throws Exception {
            LiquidacionComision c = liquidacionEn(LiquidacionComision.POR_LIQUIDAR);
            mvc.perform(conEventoYPromotor("/campanas/liquidacion", daniela))
                    .andExpect(flash().attribute("ok", "Liquidación registrada correctamente"));
            assertThat(liquidaciones.findById(c.getIdLiquidacion()).orElseThrow().getEstado())
                    .isEqualTo(LiquidacionComision.PENDIENTE);
        }
    }

    @Nested
    class ActualizarLiquidacion {

        MockHttpServletRequestBuilder actualizar(LiquidacionComision l, String monto) {
            return post("/campanas/liquidacion/actualizar").sessionAttr("usuario", adminEventos())
                    .param("idLiquidacion", l.getIdLiquidacion().toString())
                    .param("cantidadIngresos", "3").param("montoComision", monto);
        }

        @Test
        void camposVacios() throws Exception {
            LiquidacionComision l = liquidacionEn(LiquidacionComision.PENDIENTE);
            mvc.perform(post("/campanas/liquidacion/actualizar").sessionAttr("usuario", adminEventos())
                            .param("idLiquidacion", l.getIdLiquidacion().toString()))
                    .andExpect(content().string(containsString("Complete todos los campos")));
        }

        @Test
        void montosMayoresACero() throws Exception {
            LiquidacionComision l = liquidacionEn(LiquidacionComision.PENDIENTE);
            mvc.perform(actualizar(l, "0")).andExpect(flash().attribute("error", "Los montos deben ser mayores a cero"));
        }

        @Test
        void pagadaNoSeModifica() throws Exception {
            LiquidacionComision l = liquidacionEn(LiquidacionComision.PAGADA);
            mvc.perform(actualizar(l, "15"))
                    .andExpect(flash().attribute("error", "La liquidación ya fue pagada y no se modifica"));
        }

        @Test
        void actualiza() throws Exception {
            LiquidacionComision l = liquidacionEn(LiquidacionComision.PENDIENTE);
            mvc.perform(actualizar(l, "15")).andExpect(flash().attribute("ok", "Liquidación actualizada correctamente"));
            assertThat(liquidaciones.findById(l.getIdLiquidacion()).orElseThrow().getMontoComision()).isEqualByComparingTo("15");
        }
    }

    @Nested
    class RegistrarPagoDeComision {

        MockHttpServletRequestBuilder pagar(LiquidacionComision l) {
            return post("/campanas/pago-comision").sessionAttr("usuario", general)
                    .param("idLiquidacion", l.getIdLiquidacion().toString())
                    .param("metodoPago", "Transferencia / Yape / Plin").param("numeroOperacion", "OP-123");
        }

        @Test
        void camposVacios() throws Exception {
            LiquidacionComision l = liquidacionEn(LiquidacionComision.PENDIENTE);
            mvc.perform(post("/campanas/pago-comision").sessionAttr("usuario", general)
                            .param("idLiquidacion", l.getIdLiquidacion().toString()))
                    .andExpect(content().string(containsString("Complete todos los campos")));
        }

        @Test
        void yaFuePagada() throws Exception {
            LiquidacionComision l = liquidacionEn(LiquidacionComision.PAGADA);
            mvc.perform(pagar(l)).andExpect(flash().attribute("error", "La liquidación ya fue pagada"));
        }

        @Test
        void registraElPagoYQuedaPagada() throws Exception {
            LiquidacionComision l = liquidacionEn(LiquidacionComision.PENDIENTE);
            mvc.perform(pagar(l)).andExpect(flash().attribute("ok", "Pago registrado correctamente"));
            LiquidacionComision guardada = liquidaciones.findById(l.getIdLiquidacion()).orElseThrow();
            assertThat(guardada.getEstado()).isEqualTo(LiquidacionComision.PAGADA);
            assertThat(guardada.getNumeroOperacion()).isEqualTo("OP-123");
        }
    }
}
