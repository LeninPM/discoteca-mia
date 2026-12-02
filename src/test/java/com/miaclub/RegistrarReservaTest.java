package com.miaclub;

import com.miaclub.model.entity.ComprobanteAdelanto;
import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.MesaBox;
import com.miaclub.model.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static com.miaclub.ReservasDatosPrueba.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba el CUS Registrar Reserva siguiendo su DAS v6. */
@SpringBootTest
@AutoConfigureMockMvc
class RegistrarReservaTest {

    @Autowired MockMvc mvc;
    @Autowired IReservaBoxRepository reservas;
    @Autowired IMesaBoxRepository mesas;
    @Autowired IEventoTematicoRepository eventos;
    @Autowired IComprobanteAdelantoRepository abonos;

    private EventoTematico evento;
    private MesaBox mesa;
    private ComprobanteAdelanto abono;

    @BeforeEach
    void preparar() {
        reservas.deleteAll();
        mesas.deleteAll();
        eventos.deleteAll();
        abonos.deleteAll();
        evento = eventos.save(evento("Noche de Salsa"));
        mesa = mesas.save(mesa(4, "Disponible"));
        abono = abonos.save(abono());
    }

    private MockHttpServletRequestBuilder reserva(int personas, Long idAbono) {
        MockHttpServletRequestBuilder r = post("/reservas/registrar").sessionAttr("usuario", encargado())
                .param("idEvento", evento.getIdEvento().toString()).param("idMesaBox", mesa.getIdMesaBox().toString())
                .param("nombreCliente", "Carlos").param("dniCliente", "12345678").param("celularCliente", "987654321")
                .param("numeroPersonas", String.valueOf(personas));
        return idAbono == null ? r : r.param("idComprobante", idAbono.toString());
    }

    @Test
    void muestraElFormularioConLosCombos() throws Exception {
        mvc.perform(get("/reservas/registrar").sessionAttr("usuario", encargado()))
                .andExpect(content().string(containsString("Noche de Salsa")))
                .andExpect(content().string(containsString("Zona central")))
                .andExpect(content().string(containsString("N.° " + abono.getIdComprobante())));
    }

    @Test
    void datosDelClienteVacios() throws Exception {
        mvc.perform(post("/reservas/registrar").sessionAttr("usuario", encargado()))
                .andExpect(content().string(containsString("Complete los datos del cliente")));
        assertThat(reservas.count()).isZero();
    }

    @Test
    void capacidadSuperada() throws Exception {
        mvc.perform(reserva(5, abono.getIdComprobante()))
                .andExpect(flash().attribute("error", "La capacidad del box o mesa fue superada"));
        assertThat(reservas.count()).isZero();
    }

    @Test
    void sinAbonoConfirmado() throws Exception {
        mvc.perform(reserva(4, null))
                .andExpect(flash().attribute("error", "No se pudo confirmar el abono"));
        assertThat(reservas.count()).isZero();
    }

    @Test
    void reservaCorrectaAsociaElAbonoYReservaLaMesa() throws Exception {
        mvc.perform(reserva(4, abono.getIdComprobante()))
                .andExpect(redirectedUrl("/reservas/registrar"))
                .andExpect(flash().attribute("ok", "Reserva registrada correctamente"));
        Long idReserva = reservas.findAll().getFirst().getIdReserva();
        assertThat(abonos.findById(abono.getIdComprobante()).orElseThrow().getIdReserva()).isEqualTo(idReserva);
        assertThat(mesas.findById(mesa.getIdMesaBox()).orElseThrow().getEstado()).isEqualTo("Reservada");
    }

    @Test
    void elMismoAbonoNoSirveDosVeces() throws Exception {
        mvc.perform(reserva(4, abono.getIdComprobante())).andExpect(flash().attributeExists("ok"));
        EventoTematico otro = eventos.save(evento("Fiesta Neón"));
        evento = otro;
        mvc.perform(reserva(4, abono.getIdComprobante()))
                .andExpect(flash().attribute("error", "No se pudo confirmar el abono"));
    }

    @Test
    void mismaMesaMismoEventoNoDisponible() throws Exception {
        mvc.perform(reserva(4, abono.getIdComprobante())).andExpect(flash().attributeExists("ok"));
        ComprobanteAdelanto otroAbono = abonos.save(abono());
        mvc.perform(reserva(2, otroAbono.getIdComprobante()))
                .andExpect(flash().attribute("error", "Box o mesa no disponible"));
    }

    @Test
    void cadaReservaSubeLaVersionDeLaMesaAunqueYaEsteReservada() throws Exception {
        mesa.setEstado("Reservada");                // ya reservada para otro evento: su estado no cambiará
        mesa = mesas.save(mesa);
        long antes = mesa.getVersion();
        mvc.perform(reserva(4, abono.getIdComprobante())).andExpect(flash().attributeExists("ok"));
        // si no subiera, dos reservas simultáneas de esta mesa no chocarían entre sí
        assertThat(mesas.findById(mesa.getIdMesaBox()).orElseThrow().getVersion()).isGreaterThan(antes);
    }

    @Test
    void elMismoAbonoNoSeEnlazaADosReservasSimultaneas() {
        ComprobanteAdelanto reserva1 = abonos.findById(abono.getIdComprobante()).orElseThrow();   // las dos lo ven libre
        ComprobanteAdelanto reserva2 = abonos.findById(abono.getIdComprobante()).orElseThrow();
        reserva1.setIdReserva(100L);
        abonos.save(reserva1);
        reserva2.setIdReserva(200L);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> abonos.save(reserva2))
                .isInstanceOf(org.springframework.orm.ObjectOptimisticLockingFailureException.class);
        assertThat(abonos.findById(abono.getIdComprobante()).orElseThrow().getIdReserva()).isEqualTo(100L);
    }
}
