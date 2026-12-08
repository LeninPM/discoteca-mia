package com.miaclub;

import com.miaclub.model.entity.ComprobanteAdelanto;
import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.MesaBox;
import com.miaclub.model.entity.ReservaBox;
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
@org.springframework.context.annotation.Import(RegistrarAbonoTest.BancoSinRespuesta.class)   // medio de pago cuyo banco no responde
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

    /** El abono (monto y medio de pago) se registra en el mismo formulario de la reserva. */
    private MockHttpServletRequestBuilder reserva(int personas, String medioPago) {
        return reserva(personas, medioPago, "100");
    }

    private MockHttpServletRequestBuilder reserva(int personas, String medioPago, String monto) {
        return post("/reservas/registrar").sessionAttr("usuario", encargado())
                .param("idEvento", evento.getIdEvento().toString()).param("idMesaBox", mesa.getIdMesaBox().toString())
                .param("nombreCliente", "Carlos").param("dniCliente", "12345678").param("celularCliente", "987654321")
                .param("numeroPersonas", String.valueOf(personas)).param("monto", monto).param("medioPago", medioPago);
    }

    @Test
    void muestraElFormularioConLosCombos() throws Exception {
        mvc.perform(get("/reservas/registrar").sessionAttr("usuario", encargado()))
                .andExpect(content().string(containsString("Noche de Salsa")))
                .andExpect(content().string(containsString("Medio de pago")));
    }

    @Test
    void consultarDisponibilidadEnElMismoFormulario() throws Exception {   // <<include>> Consultar Disponibilidad
        mvc.perform(post("/reservas/registrar/disponibilidad").sessionAttr("usuario", encargado())
                        .param("idEvento", evento.getIdEvento().toString()))
                .andExpect(content().string(containsString("Zona central")))
                .andExpect(content().string(containsString("name=\"idMesaBox\"")));
    }

    @Test
    void datosDelClienteVacios() throws Exception {
        mvc.perform(post("/reservas/registrar").sessionAttr("usuario", encargado()))
                .andExpect(content().string(containsString("Complete los datos del cliente")));
        assertThat(reservas.count()).isZero();
    }

    @Test
    void capacidadSuperada() throws Exception {
        mvc.perform(reserva(5, "Efectivo"))
                .andExpect(flash().attribute("error", "La capacidad del box o mesa fue superada"));
        assertThat(reservas.count()).isZero();
    }

    @Test
    void sinAbonoConfirmado() throws Exception {
        mvc.perform(reserva(4, "Banco de prueba sin respuesta"))
                .andExpect(flash().attribute("error", "No se pudo confirmar el abono"));
        assertThat(reservas.count()).isZero();
        assertThat(abonos.count()).isEqualTo(1);   // solo el del @BeforeEach: no quedó un abono suelto
    }

    @Test
    void reservaCorrectaAsociaElAbonoYReservaLaMesa() throws Exception {
        mvc.perform(reserva(4, "Efectivo"))
                .andExpect(redirectedUrl("/reservas/registrar"))
                .andExpect(flash().attribute("ok", "Reserva registrada correctamente"));
        ReservaBox r = reservas.findAll().get(0);
        ComprobanteAdelanto nuevo = abonos.findById(r.getIdComprobante()).orElseThrow();   // <<include>> Registrar Abono
        assertThat(nuevo.getIdReserva()).isEqualTo(r.getIdReserva());
        assertThat(mesas.findById(mesa.getIdMesaBox()).orElseThrow().getEstado()).isEqualTo("Reservada");
    }

    @Test
    void abonoMenorAlMinimoNoReserva() throws Exception {
        mvc.perform(reserva(4, "Efectivo", "20"))
                .andExpect(flash().attribute("error", "El abono no alcanza el mínimo requerido"));
        assertThat(reservas.count()).isZero();
    }

    @Test
    void mismaMesaMismoEventoNoDisponible() throws Exception {
        mvc.perform(reserva(4, "Efectivo")).andExpect(flash().attributeExists("ok"));
        long abonosAntes = abonos.count();
        mvc.perform(reserva(2, "Efectivo"))
                .andExpect(flash().attribute("error", "Box o mesa no disponible"));
        assertThat(abonos.count()).isEqualTo(abonosAntes);   // no se cobra un abono si el box no está libre
    }

    @Test
    void cadaReservaSubeLaVersionDeLaMesaAunqueYaEsteReservada() throws Exception {
        mesa.setEstado("Reservada");                // ya reservada para otro evento: su estado no cambiará
        mesa = mesas.save(mesa);
        long antes = mesa.getVersion();
        mvc.perform(reserva(4, "Efectivo")).andExpect(flash().attributeExists("ok"));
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
