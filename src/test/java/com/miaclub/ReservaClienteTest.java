package com.miaclub;

import com.miaclub.model.entity.ComprobanteAdelanto;
import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.MesaBox;
import com.miaclub.model.entity.ReservaBox;
import com.miaclub.model.entity.Usuario;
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
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * El cliente (rol "Usuario", actor Usuario de la ECUS v5 de Registrar Reserva) se registra, entra y reserva:
 * registra su abono, consulta la disponibilidad y registra la reserva. No ve las pantallas del personal
 * ni puede usar el abono de otra persona.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ReservaClienteTest {

    @Autowired MockMvc mvc;
    @Autowired IReservaBoxRepository reservas;
    @Autowired IMesaBoxRepository mesas;
    @Autowired IEventoTematicoRepository eventos;
    @Autowired IComprobanteAdelantoRepository abonos;
    @Autowired IUsuarioRepository usuarios;

    private EventoTematico evento;
    private MesaBox mesa;

    @BeforeEach
    void preparar() {
        reservas.deleteAll();
        mesas.deleteAll();
        eventos.deleteAll();
        abonos.deleteAll();
        evento = eventos.save(evento("Noche de Salsa"));
        mesa = mesas.save(mesa(4, "Disponible"));
    }

    static Usuario cliente(long id, String nombres, String dni) {
        Usuario u = new Usuario();
        u.setIdUsuario(id);
        u.setNombres(nombres);
        u.setDni(dni);
        u.setCorreo(nombres.toLowerCase() + "@cliente.test");
        u.setRol(Usuario.CLIENTE);
        return u;
    }

    private ComprobanteAdelanto abonoDe(Long idUsuario) {
        ComprobanteAdelanto a = abono();
        a.setIdUsuario(idUsuario);
        return abonos.save(a);
    }

    private MockHttpServletRequestBuilder reserva(Usuario quien, Long idAbono) {
        return post("/reservas/registrar").sessionAttr("usuario", quien)
                .param("idEvento", evento.getIdEvento().toString()).param("idMesaBox", mesa.getIdMesaBox().toString())
                .param("nombreCliente", quien.getNombres()).param("dniCliente", quien.getDni())
                .param("celularCliente", "987654321").param("numeroPersonas", "3")
                .param("idComprobante", idAbono.toString());
    }

    @Test
    void elRegistroCreaUnClienteQuePuedeEntrarYReservar() throws Exception {
        usuarios.deleteAll();
        mvc.perform(post("/usuarios/registro").param("nombres", "Ana").param("dni", "45678901")
                        .param("correo", "ana@cliente.test").param("contrasena", "unaClaveSegura1")
                        .param("confirmarContrasena", "unaClaveSegura1"))
                .andExpect(flash().attribute("ok", "Usuario registrado correctamente"));
        assertThat(usuarios.findByCorreo("ana@cliente.test").orElseThrow().getRol()).isEqualTo(Usuario.CLIENTE);
        mvc.perform(post("/login").param("correo", "ana@cliente.test").param("contrasena", "unaClaveSegura1"))
                .andExpect(redirectedUrl("/panel"))
                .andExpect(flash().attribute("ok", "Bienvenido usuario"));
    }

    @Test
    void elClienteVeSoloLasPantallasDeReserva() throws Exception {
        Usuario ana = cliente(101, "Ana", "45678901");
        mvc.perform(get("/reservas/disponibilidad").sessionAttr("usuario", ana)).andExpect(status().isOk());
        mvc.perform(get("/reservas/abono").sessionAttr("usuario", ana)).andExpect(status().isOk());
        mvc.perform(get("/reservas/registrar").sessionAttr("usuario", ana)).andExpect(status().isOk());
        for (String ruta : new String[]{"/reservas/estado-mesa", "/usuarios/gestion", "/comanda/liquidar", "/acceso/ingreso"}) {
            mvc.perform(get(ruta).sessionAttr("usuario", ana))
                    .andExpect(redirectedUrl("/panel"))
                    .andExpect(flash().attribute("error", "No tiene permiso para esta opción"));
        }
        mvc.perform(get("/panel").sessionAttr("usuario", ana))
                .andExpect(content().string(containsString("Gestión de reservas")))
                .andExpect(content().string(not(containsString("Estado de mesas"))));
    }

    @Test
    void elFormularioTraeSusDatosYSoloSusAbonos() throws Exception {
        Usuario ana = cliente(101, "Ana", "45678901");
        ComprobanteAdelanto propio = abonoDe(101L);
        ComprobanteAdelanto ajeno = abonoDe(202L);
        mvc.perform(get("/reservas/registrar").sessionAttr("usuario", ana))
                .andExpect(content().string(containsString("value=\"45678901\"")))
                .andExpect(content().string(containsString("N.° " + propio.getIdComprobante())))
                .andExpect(content().string(not(containsString("N.° " + ajeno.getIdComprobante() + " "))));
    }

    @Test
    void elAbonoQueRegistraElClienteQuedaASuNombre() throws Exception {
        Usuario ana = cliente(101, "Ana", "45678901");
        mvc.perform(post("/reservas/abono").sessionAttr("usuario", ana)
                        .param("monto", "100").param("medioPago", "Efectivo"))
                .andExpect(flash().attribute("ok", "Abono registrado correctamente"));
        assertThat(abonos.findAll().get(0).getIdUsuario()).isEqualTo(101L);
    }

    @Test
    void noPuedeUsarElAbonoDeOtraPersona() throws Exception {
        ComprobanteAdelanto ajeno = abonoDe(202L);
        mvc.perform(reserva(cliente(101, "Ana", "45678901"), ajeno.getIdComprobante()))
                .andExpect(flash().attribute("error", "No se pudo confirmar el abono"));
        assertThat(reservas.count()).isZero();
    }

    @Test
    void reservaConSuAbono() throws Exception {
        ComprobanteAdelanto propio = abonoDe(101L);
        mvc.perform(reserva(cliente(101, "Ana", "45678901"), propio.getIdComprobante()))
                .andExpect(flash().attribute("ok", "Reserva registrada correctamente"));
        ReservaBox r = reservas.findAll().get(0);
        assertThat(r.getIdUsuario()).isEqualTo(101L);
        assertThat(r.getDniCliente()).isEqualTo("45678901");
        assertThat(mesas.findById(mesa.getIdMesaBox()).orElseThrow().getEstado()).isEqualTo("Reservada");
    }
}
