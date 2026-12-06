package com.miaclub;

import com.miaclub.model.entity.ComprobanteAdelanto;
import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.MesaBox;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.repository.IComprobanteAdelantoRepository;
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
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Relaciones <<include>> del diagrama de casos de uso: el CUS base abre la pantalla del CUS incluido
 * y este le devuelve el dato elegido (como pidió el profesor).
 */
@SpringBootTest
@AutoConfigureMockMvc
class IncludeTest {

    @Autowired MockMvc mvc;
    @Autowired IReservaBoxRepository reservas;
    @Autowired IMesaBoxRepository mesas;
    @Autowired IEventoTematicoRepository eventos;
    @Autowired IComprobanteAdelantoRepository abonos;

    private EventoTematico evento;
    private MesaBox libre;

    @BeforeEach
    void preparar() {
        reservas.deleteAll();
        abonos.deleteAll();
        mesas.deleteAll();
        eventos.deleteAll();
        evento = eventos.save(evento("Noche de Salsa"));
        libre = mesas.save(mesa(4, "Disponible"));
    }

    @Test
    void registrarReservaAbreConsultarDisponibilidadYAbono() throws Exception {
        mvc.perform(get("/reservas/registrar").sessionAttr("usuario", encargado()))
                .andExpect(content().string(containsString("/reservas/disponibilidad?volver=reserva")))
                .andExpect(content().string(containsString("/reservas/abono?volver=reserva")));
    }

    @Test
    void consultarDisponibilidadDevuelveElBoxElegido() throws Exception {
        mvc.perform(post("/reservas/disponibilidad").sessionAttr("usuario", encargado())
                        .param("idEvento", evento.getIdEvento().toString()).param("volver", "reserva"))
                .andExpect(content().string(containsString("/reservas/registrar?idEvento=" + evento.getIdEvento()
                        + "&amp;idMesaBox=" + libre.getIdMesaBox())));
    }

    @Test
    void registrarReservaRecibeLosDatosDelIncluido() throws Exception {
        mvc.perform(get("/reservas/registrar").sessionAttr("usuario", encargado())
                        .param("idEvento", evento.getIdEvento().toString())
                        .param("idMesaBox", libre.getIdMesaBox().toString()))
                .andExpect(content().string(containsString("value=\"" + libre.getIdMesaBox() + "\" selected")));
    }

    @Test
    void registrarAbonoVuelveAReservaConElAbono() throws Exception {
        mvc.perform(post("/reservas/abono").sessionAttr("usuario", encargado())
                        .param("monto", "100").param("medioPago", "Tarjeta").param("volver", "reserva"))
                .andExpect(redirectedUrlPattern("/reservas/registrar?idComprobante=*"));
    }

    @Test
    void ingresoDeAforoAbreConsultarBoletoYRecibeElCodigo() throws Exception {
        Usuario seguridad = encargado();
        seguridad.setRol("Seguridad");
        mvc.perform(get("/acceso/ingreso").sessionAttr("usuario", seguridad))
                .andExpect(content().string(containsString("/acceso/boleto?volver=ingreso")));
        mvc.perform(get("/acceso/ingreso").sessionAttr("usuario", seguridad).param("boletoODni", "QR-123"))
                .andExpect(content().string(containsString("value=\"QR-123\"")));
    }
}
