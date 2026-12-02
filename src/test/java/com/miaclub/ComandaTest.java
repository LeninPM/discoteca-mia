package com.miaclub;

import com.miaclub.model.entity.*;
import com.miaclub.model.repository.*;
import com.miaclub.strategy.MetodoPagoStrategy;
import com.miaclub.strategy.ResultadoPago;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static com.miaclub.ReservasDatosPrueba.mesa;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba, siguiendo sus DAS v6, los 5 CUS del módulo Comanda. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(ComandaTest.EntidadesDePrueba.class)
class ComandaTest {

    /** Medios de pago de prueba: la entidad financiera rechaza o no responde. */
    @TestConfiguration
    static class EntidadesDePrueba {
        @Bean
        MetodoPagoStrategy tarjetaRechazada() {
            return estrategia("Tarjeta rechazada", ResultadoPago.Respuesta.RECHAZADA);
        }

        @Bean
        MetodoPagoStrategy bancoSinRespuesta() {
            return estrategia("Banco sin respuesta", ResultadoPago.Respuesta.SIN_RESPUESTA);
        }

        static MetodoPagoStrategy estrategia(String tipo, ResultadoPago.Respuesta respuesta) {
            return new MetodoPagoStrategy() {
                public String tipo() { return tipo; }
                public ResultadoPago procesar(BigDecimal monto) { return new ResultadoPago(respuesta, null, tipo); }
            };
        }
    }

    @Autowired MockMvc mvc;
    @Autowired IListadoProductoRepository productos;
    @Autowired IMesaBoxRepository mesas;
    @Autowired IComandaPedidoRepository comandas;
    @Autowired ITransaccionPagoRepository transacciones;
    @Autowired IComprobantePagoRepository comprobantes;

    final Usuario bartender = new Usuario();
    final Usuario cajero = new Usuario();
    ListadoProducto cerveza;
    ListadoProducto ron;   // sin stock
    MesaBox mesa;

    @BeforeEach
    void preparar() {
        comprobantes.deleteAll();
        transacciones.deleteAll();
        comandas.deleteAll();
        productos.deleteAll();
        mesas.deleteAll();
        cerveza = productos.save(producto("Cerveza Pilsen", "Cerveza", "12.00", 10));
        ron = productos.save(producto("Ron Cartavio", "Licor", "85.00", 0));
        mesa = mesas.save(mesa(4, "Ocupada"));
        bartender.setCorreo("bartender@miaclub.test");
        bartender.setRol("Bartender");
        cajero.setCorreo("cajero@miaclub.test");
        cajero.setRol("Cajero");
    }

    ListadoProducto producto(String nombre, String categoria, String precio, int stock) {
        ListadoProducto p = new ListadoProducto();
        p.setNombre(nombre);
        p.setCategoria(categoria);
        p.setPrecio(new BigDecimal(precio));
        p.setStockActual(stock);
        p.setStockMinimo(1);
        return p;
    }

    ComandaPedido comanda(String estado) {
        ComandaPedido c = new ComandaPedido();
        c.setIdMesaBox(mesa.getIdMesaBox());
        c.setFechaHora(LocalDateTime.now());
        c.setTotal(new BigDecimal("24.00"));
        c.setEstado(estado);
        c.getDetalle().add(new LineaComanda(cerveza.getIdProducto(), 2, new BigDecimal("12.00")));
        return comandas.save(c);
    }

    @Nested
    class ConsultarCatalogo {

        @Test
        void sinCategoria() throws Exception {
            mvc.perform(post("/comanda/catalogo").sessionAttr("usuario", bartender))
                    .andExpect(content().string(containsString("Seleccione una categoría")));
        }

        @Test
        void sinProductosConStock() throws Exception {
            mvc.perform(post("/comanda/catalogo").sessionAttr("usuario", bartender).param("categoria", "Licor"))
                    .andExpect(flash().attribute("error", "No hay productos disponibles"));
        }

        @Test
        void muestraLosDisponibles() throws Exception {
            mvc.perform(post("/comanda/catalogo").sessionAttr("usuario", bartender).param("categoria", "Cerveza"))
                    .andExpect(content().string(containsString("Cerveza Pilsen")));
        }
    }

    @Nested
    class RegistrarComanda {

        MockHttpSession sesion = new MockHttpSession();

        MockHttpServletRequestBuilder agregar(ListadoProducto p, String cantidad) {
            return post("/comanda/formulario/agregar").session(sesion).sessionAttr("usuario", bartender)
                    .param("idMesaBox", mesa.getIdMesaBox().toString())
                    .param("idProducto", p.getIdProducto().toString()).param("cantidad", cantidad);
        }

        @Test
        void camposVacios() throws Exception {
            mvc.perform(post("/comanda/formulario/agregar").sessionAttr("usuario", bartender)
                            .param("idMesaBox", mesa.getIdMesaBox().toString()))
                    .andExpect(content().string(containsString("Complete todos los campos")));
        }

        @Test
        void registrarSinPedido() throws Exception {
            mvc.perform(post("/comanda/formulario").sessionAttr("usuario", bartender))
                    .andExpect(flash().attribute("error", "Complete todos los campos"));
        }

        @Test
        void stockInsuficiente() throws Exception {
            mvc.perform(agregar(cerveza, "11")).andExpect(redirectedUrl("/comanda/formulario"));
            mvc.perform(post("/comanda/formulario").session(sesion).sessionAttr("usuario", bartender))
                    .andExpect(flash().attribute("error", "Stock insuficiente"));
            assertThat(comandas.count()).isZero();
        }

        @Test
        void agregaVariasVecesYRegistraConElTotal() throws Exception {
            mvc.perform(agregar(cerveza, "2"));
            mvc.perform(agregar(cerveza, "1"));   // se suma al mismo producto
            mvc.perform(post("/comanda/formulario").session(sesion).sessionAttr("usuario", bartender))
                    .andExpect(flash().attribute("ok", "Comanda registrada correctamente"));
            ComandaPedido c = comandas.findAll().getFirst();
            assertThat(c.getTotal()).isEqualByComparingTo("36.00");   // 3 x S/ 12
            assertThat(c.getEstado()).isEqualTo(ComandaPedido.PENDIENTE);
            assertThat(productos.findById(cerveza.getIdProducto()).orElseThrow().getStockActual()).isEqualTo(7);
            assertThat(sesion.getAttribute("pedido")).isNull();   // el pedido en curso se limpia
        }
    }

    @Nested
    class ActualizarComanda {

        MockHttpServletRequestBuilder liquidar(ComandaPedido c, String metodo) {
            return post("/comanda/liquidar").sessionAttr("usuario", cajero)
                    .param("idComanda", c.getIdComanda().toString()).param("metodoPago", metodo);
        }

        @Test
        void camposVacios() throws Exception {
            ComandaPedido c = comanda(ComandaPedido.PENDIENTE);
            mvc.perform(post("/comanda/liquidar").sessionAttr("usuario", cajero)
                            .param("idComanda", c.getIdComanda().toString()))
                    .andExpect(content().string(containsString("Complete todos los campos")));
        }

        @Test
        void yaFueLiquidada() throws Exception {
            ComandaPedido c = comanda(ComandaPedido.LIQUIDADA);
            mvc.perform(liquidar(c, "Efectivo")).andExpect(flash().attribute("error", "La comanda ya fue liquidada"));
        }

        @Test
        void pagoRechazado() throws Exception {
            ComandaPedido c = comanda(ComandaPedido.PENDIENTE);
            mvc.perform(liquidar(c, "Tarjeta rechazada")).andExpect(flash().attribute("error", "El pago fue rechazado"));
            assertThat(transacciones.count()).isZero();
        }

        @Test
        void liquidaConTransaccionYBoleta() throws Exception {
            ComandaPedido c = comanda(ComandaPedido.PENDIENTE);
            mvc.perform(liquidar(c, "Tarjeta")).andExpect(flash().attribute("ok", "Comanda actualizada correctamente"));
            assertThat(comandas.findById(c.getIdComanda()).orElseThrow().getEstado()).isEqualTo(ComandaPedido.LIQUIDADA);
            assertThat(transacciones.existsByIdComanda(c.getIdComanda())).isTrue();
            assertThat(comprobantes.findByIdComanda(c.getIdComanda()).orElseThrow().getSerieNumero()).startsWith("B001-");
        }
    }

    @Nested
    class RegistrarTransaccion {

        MockHttpServletRequestBuilder pagar(ComandaPedido c, String metodo, String monto) {
            return post("/comanda/transaccion").sessionAttr("usuario", cajero)
                    .param("idComanda", c.getIdComanda().toString()).param("metodoPago", metodo).param("monto", monto);
        }

        @Test
        void montoInsuficiente() throws Exception {
            ComandaPedido c = comanda(ComandaPedido.PENDIENTE);
            mvc.perform(pagar(c, "Efectivo", "20")).andExpect(flash().attribute("error", "El monto es insuficiente"));
        }

        @Test
        void operacionRechazada() throws Exception {
            ComandaPedido c = comanda(ComandaPedido.PENDIENTE);
            mvc.perform(pagar(c, "Tarjeta rechazada", "24")).andExpect(flash().attribute("error", "Operación rechazada"));
        }

        @Test
        void sinRespuesta() throws Exception {
            ComandaPedido c = comanda(ComandaPedido.PENDIENTE);
            mvc.perform(pagar(c, "Banco sin respuesta", "24"))
                    .andExpect(flash().attribute("error", "No hay respuesta de la entidad financiera"));
        }

        @Test
        void registraYLiquidaLaComanda() throws Exception {
            ComandaPedido c = comanda(ComandaPedido.PENDIENTE);
            mvc.perform(pagar(c, "Efectivo", "50"))
                    .andExpect(flash().attribute("ok", "Transacción registrada correctamente"))
                    .andExpect(flash().attribute("detalle", containsString("vuelto S/ 26.00")));
            assertThat(transacciones.findAll().getFirst().getMonto()).isEqualByComparingTo("24.00");   // se guarda lo cobrado
            assertThat(comandas.findById(c.getIdComanda()).orElseThrow().getEstado()).isEqualTo(ComandaPedido.LIQUIDADA);
            // un segundo clic ya no cobra otra vez
            mvc.perform(pagar(c, "Efectivo", "50")).andExpect(flash().attribute("error", "La comanda ya fue liquidada"));
            assertThat(transacciones.count()).isEqualTo(1);
        }
    }

    @Nested
    class CambiosSimultaneos {

        @Test
        void elSegundoCobroDeLaMismaComandaFalla() {
            ComandaPedido c = comanda(ComandaPedido.PENDIENTE);
            ComandaPedido cajero1 = comandas.findById(c.getIdComanda()).orElseThrow();   // los dos leen "Pendiente"
            ComandaPedido cajero2 = comandas.findById(c.getIdComanda()).orElseThrow();
            cajero1.setEstado(ComandaPedido.LIQUIDADA);
            comandas.save(cajero1);                                                       // el primero cobra
            cajero2.setEstado(ComandaPedido.LIQUIDADA);
            org.assertj.core.api.Assertions.assertThatThrownBy(() -> comandas.save(cajero2))   // el segundo no puede
                    .isInstanceOf(org.springframework.orm.ObjectOptimisticLockingFailureException.class);
        }

        @Test
        void elStockNoSePisaEntreDosVentas() {
            ListadoProducto venta1 = productos.findById(cerveza.getIdProducto()).orElseThrow();
            ListadoProducto venta2 = productos.findById(cerveza.getIdProducto()).orElseThrow();
            venta1.setStockActual(venta1.getStockActual() - 8);
            productos.save(venta1);
            venta2.setStockActual(venta2.getStockActual() - 8);
            org.assertj.core.api.Assertions.assertThatThrownBy(() -> productos.save(venta2))
                    .isInstanceOf(org.springframework.orm.ObjectOptimisticLockingFailureException.class);
            assertThat(productos.findById(cerveza.getIdProducto()).orElseThrow().getStockActual()).isEqualTo(2);
        }
    }

    @Nested
    class RegistrarComprobanteDePago {

        MockHttpServletRequestBuilder emitir(ComandaPedido c, String tipo, String documento) {
            return post("/comanda/comprobante").sessionAttr("usuario", cajero)
                    .param("idComanda", c.getIdComanda().toString()).param("tipo", tipo).param("documento", documento);
        }

        @Test
        void documentoNoValido() throws Exception {
            ComandaPedido c = comanda(ComandaPedido.LIQUIDADA);
            mvc.perform(emitir(c, "Boleta", "1234")).andExpect(flash().attribute("error", "El DNI/RUC no es válido"));
        }

        @Test
        void comandaSinPago() throws Exception {
            ComandaPedido c = comanda(ComandaPedido.PENDIENTE);
            mvc.perform(emitir(c, "Boleta", "12345678"))
                    .andExpect(flash().attribute("error", "La comanda no tiene un pago registrado"));
        }

        @Test
        void emiteFacturaConRuc() throws Exception {
            ComandaPedido c = comanda(ComandaPedido.LIQUIDADA);
            TransaccionPago t = new TransaccionPago();
            t.setIdComanda(c.getIdComanda());
            t.setMonto(c.getTotal());
            transacciones.save(t);
            mvc.perform(emitir(c, "Factura", "20123456789"))
                    .andExpect(flash().attribute("ok", "Comprobante registrado correctamente"));
            ComprobantePago comprobante = comprobantes.findByIdComanda(c.getIdComanda()).orElseThrow();
            assertThat(comprobante.getSerieNumero()).startsWith("F001-");
            assertThat(comprobante.getDocumento()).isEqualTo("20123456789");
        }

        @Test
        void soloLoUsaElCajero() throws Exception {
            mvc.perform(post("/comanda/comprobante").sessionAttr("usuario", bartender))
                    .andExpect(redirectedUrl("/"))
                    .andExpect(content().string(not(containsString("Boleta"))));
        }
    }
}
