package com.miaclub;

import com.miaclub.model.entity.ComprobanteAdelanto;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.repository.IComprobanteAdelantoRepository;
import com.miaclub.model.repository.ILogAuditoriaRepository;
import com.miaclub.strategy.MetodoPagoStrategy;
import com.miaclub.strategy.ResultadoPago;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba el CUS Registrar Abono siguiendo su DAS v6. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(RegistrarAbonoTest.BancoSinRespuesta.class)
class RegistrarAbonoTest {

    /** Medio de pago de prueba cuya entidad financiera no responde (camino "banco sin respuesta"). */
    @TestConfiguration
    static class BancoSinRespuesta {
        @Bean
        MetodoPagoStrategy bancoCaido() {
            return new MetodoPagoStrategy() {
                public String tipo() { return "Banco de prueba sin respuesta"; }
                public ResultadoPago procesar(BigDecimal monto) {
                    return new ResultadoPago(ResultadoPago.Respuesta.SIN_RESPUESTA, null, "sin respuesta");
                }
            };
        }
    }

    @Autowired MockMvc mvc;
    @Autowired IComprobanteAdelantoRepository abonos;
    @Autowired ILogAuditoriaRepository logs;

    private final Usuario encargado = new Usuario();

    @BeforeEach
    void limpiar() {
        abonos.deleteAll();
        logs.deleteAll();
        encargado.setNombres("Ana");
        encargado.setCorreo("ana@miaclub.test");
        encargado.setRol("Encargado de Reservas");
    }

    @Test
    void muestraElFormulario() throws Exception {
        mvc.perform(get("/reservas/abono").sessionAttr("usuario", encargado))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Registrar abono")))
                .andExpect(content().string(containsString("Transferencia / Yape / Plin")));
    }

    @Test
    void camposVacios() throws Exception {
        mvc.perform(post("/reservas/abono").sessionAttr("usuario", encargado))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Complete todos los campos")));
        assertThat(abonos.count()).isZero();
    }

    @Test
    void montoMenorAlMinimo() throws Exception {
        mvc.perform(post("/reservas/abono").sessionAttr("usuario", encargado)
                        .param("monto", "20").param("medioPago", "Efectivo"))
                .andExpect(flash().attribute("error", "El abono no alcanza el mínimo requerido"));
        assertThat(abonos.count()).isZero();
    }

    @Test
    void bancoSinRespuesta() throws Exception {
        mvc.perform(post("/reservas/abono").sessionAttr("usuario", encargado)
                        .param("monto", "100").param("medioPago", "Banco de prueba sin respuesta"))
                .andExpect(flash().attribute("error", "No hay respuesta de la entidad financiera"));
        assertThat(abonos.count()).isZero();
        assertThat(logs.count()).isZero();
    }

    @Test
    void abonoValidoGeneraConstanciaYQuedaEnElLog() throws Exception {
        mvc.perform(post("/reservas/abono").sessionAttr("usuario", encargado)
                        .param("monto", "100").param("medioPago", "Tarjeta"))
                .andExpect(redirectedUrl("/reservas/abono"))
                .andExpect(flash().attribute("ok", "Abono registrado correctamente"))
                .andExpect(flash().attributeExists("constancia"));
        ComprobanteAdelanto abono = abonos.findAll().getFirst();
        assertThat(abono.getNumeroOperacion()).matches("\\d{6}");   // autorización que devolvió la entidad
        assertThat(abono.getIdReserva()).isNull();                    // aún no se usa en una reserva
        assertThat(logs.findAll()).singleElement().satisfies(l -> {
            assertThat(l.getOperacion()).isEqualTo("Registrar Abono");
            assertThat(l.getUsuario()).isEqualTo("ana@miaclub.test");
        });
    }
}
