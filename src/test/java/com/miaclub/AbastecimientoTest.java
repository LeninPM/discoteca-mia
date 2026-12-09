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

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba, siguiendo sus DAS v6, los 7 CUS del módulo Abastecimiento de Insumos. */
@SpringBootTest
@AutoConfigureMockMvc
class AbastecimientoTest {

    @Autowired MockMvc mvc;
    @Autowired IListadoProductoRepository productos;
    @Autowired IProveedorRepository proveedores;
    @Autowired IOrdenCompraRepository ordenes;
    @Autowired IMovimientoAlmacenRepository movimientos;
    @Autowired IReclamoRepository reclamos;

    final Usuario almacen = new Usuario();
    final Usuario general = new Usuario();
    ListadoProducto cerveza;   // bajo el mínimo (40 de 60)
    ListadoProducto vodka;     // con stock suficiente (15, mínimo 5)
    Proveedor proveedor;

    @BeforeEach
    void preparar() {
        reclamos.deleteAll();
        movimientos.deleteAll();
        ordenes.deleteAll();
        productos.deleteAll();
        proveedores.deleteAll();
        cerveza = productos.save(producto("Cerveza Pilsen", "Cerveza", 40, 60));
        vodka = productos.save(producto("Vodka Absolut", "Licor", 15, 5));
        Proveedor p = new Proveedor();
        p.setRazonSocial("Distribuidora Andina");
        proveedor = proveedores.save(p);
        almacen.setCorreo("almacen@miaclub.test");
        almacen.setRol("Encargado de Almacén");
        general.setCorreo("general@miaclub.test");
        general.setRol("Administrador General");
    }

    ListadoProducto producto(String nombre, String categoria, int stock, int minimo) {
        ListadoProducto p = new ListadoProducto();
        p.setNombre(nombre);
        p.setCategoria(categoria);
        p.setPrecio(new BigDecimal("10"));
        p.setStockActual(stock);
        p.setStockMinimo(minimo);
        return p;
    }

    OrdenCompra orden(String estado, int cantidadCerveza) {
        OrdenCompra o = new OrdenCompra();
        o.setIdProveedor(proveedor.getIdProveedor());
        o.setFecha(LocalDate.now());
        o.setTotal(new BigDecimal("100"));
        o.setEstado(estado);
        o.getDetalle().add(new LineaOrdenCompra(cerveza.getIdProducto(), cantidadCerveza));
        return ordenes.save(o);
    }

    int stockDe(ListadoProducto p) {
        return productos.findById(p.getIdProducto()).orElseThrow().getStockActual();
    }

    @Nested
    class ConsultarStock {

        @Test
        void sinProductoNiCategoria() throws Exception {
            mvc.perform(post("/abastecimiento/stock").sessionAttr("usuario", almacen))
                    .andExpect(flash().attribute("error", "Ingrese un producto o categoría"));
        }

        @Test
        void sinResultados() throws Exception {
            mvc.perform(post("/abastecimiento/stock").sessionAttr("usuario", almacen).param("producto", "whisky"))
                    .andExpect(flash().attribute("error", "No se encontraron productos"));
        }

        @Test
        void porCategoria() throws Exception {
            mvc.perform(post("/abastecimiento/stock").sessionAttr("usuario", almacen).param("categoria", "Licor"))
                    .andExpect(content().string(containsString("Vodka Absolut")))
                    .andExpect(content().string(not(containsString("Cerveza Pilsen"))));
        }
    }

    @Nested
    class RegistrarOrdenDeCompra {

        MockHttpServletRequestBuilder pedir(ListadoProducto p, String cantidad) {
            return post("/abastecimiento/orden").sessionAttr("usuario", almacen)
                    .param("idProveedor", proveedor.getIdProveedor().toString())
                    .param("lineas[0].idProducto", p.getIdProducto().toString()).param("lineas[0].cantidad", cantidad);
        }

        @Test
        void muestraLaGrillaConLosProductos() throws Exception {
            mvc.perform(get("/abastecimiento/orden").sessionAttr("usuario", almacen))
                    .andExpect(content().string(containsString("Cerveza Pilsen")))
                    .andExpect(content().string(containsString("Reponer")));
        }

        @Test
        void camposVacios() throws Exception {
            mvc.perform(post("/abastecimiento/orden").sessionAttr("usuario", almacen))
                    .andExpect(content().string(containsString("Complete todos los campos")));
            mvc.perform(post("/abastecimiento/orden").sessionAttr("usuario", almacen)
                            .param("idProveedor", proveedor.getIdProveedor().toString()))
                    .andExpect(flash().attribute("error", "Complete todos los campos"));
        }

        @Test
        void stockNoRequiereReposicion() throws Exception {
            mvc.perform(pedir(vodka, "10")).andExpect(flash().attribute("error", "El stock aún no requiere reposición"));
        }

        @Test
        void cantidadesMayoresACero() throws Exception {
            mvc.perform(pedir(cerveza, "0")).andExpect(flash().attribute("error", "Las cantidades deben ser mayores a cero"));
        }

        @Test
        void registraPendiente() throws Exception {
            mvc.perform(pedir(cerveza, "24")).andExpect(flash().attribute("ok", "Orden de compra registrada correctamente"));
            OrdenCompra o = ordenes.findAll().get(0);
            assertThat(o.getEstado()).isEqualTo(OrdenCompra.PENDIENTE);
            assertThat(o.getDetalle()).singleElement().satisfies(l -> assertThat(l.getCantidad()).isEqualTo(24));
            assertThat(o.getTotal()).isEqualByComparingTo("240");
        }
    }

    @Nested
    class ActualizarOrdenDeCompra {

        @Test
        void soloElAdministradorGeneral() throws Exception {
            mvc.perform(get("/abastecimiento/orden/actualizar").sessionAttr("usuario", almacen)).andExpect(redirectedUrl("/panel"));
        }

        @Test
        void camposVacios() throws Exception {
            OrdenCompra o = orden(OrdenCompra.PENDIENTE, 10);
            mvc.perform(post("/abastecimiento/orden/actualizar").sessionAttr("usuario", general)
                            .param("idOrden", o.getIdOrden().toString()))
                    .andExpect(content().string(containsString("Complete todos los campos")));
        }

        @Test
        void yaFueAtendida() throws Exception {
            OrdenCompra o = orden(OrdenCompra.RECHAZADA, 10);
            mvc.perform(post("/abastecimiento/orden/actualizar").sessionAttr("usuario", general)
                            .param("idOrden", o.getIdOrden().toString()).param("estado", "Autorizada"))
                    .andExpect(flash().attribute("error", "La orden ya fue atendida"));
        }

        @Test
        void autoriza() throws Exception {
            OrdenCompra o = orden(OrdenCompra.PENDIENTE, 10);
            mvc.perform(post("/abastecimiento/orden/actualizar").sessionAttr("usuario", general)
                            .param("idOrden", o.getIdOrden().toString()).param("estado", "Autorizada"))
                    .andExpect(flash().attribute("ok", "Orden actualizada correctamente"));
            assertThat(ordenes.findById(o.getIdOrden()).orElseThrow().getEstado()).isEqualTo(OrdenCompra.AUTORIZADA);
        }
    }

    @Nested
    class RegistrarIngresoDeProducto {

        MockHttpServletRequestBuilder recibir(OrdenCompra o, String cantidad) {
            MockHttpServletRequestBuilder r = post("/abastecimiento/ingreso-producto").sessionAttr("usuario", almacen)
                    .param("idOrden", o.getIdOrden().toString())
                    .param("recibidos[0].idProducto", cerveza.getIdProducto().toString());
            return cantidad == null ? r : r.param("recibidos[0].cantidad", cantidad);
        }

        @Test
        void muestraElDetalleDeLaOrden() throws Exception {
            OrdenCompra o = orden(OrdenCompra.AUTORIZADA, 24);
            mvc.perform(get("/abastecimiento/ingreso-producto").param("idOrden", o.getIdOrden().toString())
                            .sessionAttr("usuario", almacen))
                    .andExpect(content().string(containsString("Recibido")))
                    .andExpect(content().string(containsString("Cerveza Pilsen")));
        }

        @Test
        void camposVacios() throws Exception {
            OrdenCompra o = orden(OrdenCompra.AUTORIZADA, 24);
            mvc.perform(recibir(o, null)).andExpect(flash().attribute("error", "Complete todos los campos"));
        }

        @Test
        void ordenNoAutorizada() throws Exception {
            OrdenCompra o = orden(OrdenCompra.PENDIENTE, 24);
            mvc.perform(recibir(o, "24")).andExpect(flash().attribute("error", "La orden de compra no está autorizada"));
        }

        @Test
        void cantidadNoCoincide() throws Exception {
            OrdenCompra o = orden(OrdenCompra.AUTORIZADA, 24);
            mvc.perform(recibir(o, "20")).andExpect(flash().attribute("error", "Pedido no conforme: registre un reclamo"));
            assertThat(stockDe(cerveza)).isEqualTo(40);
        }

        @Test
        void registraYActualizaElStock() throws Exception {
            OrdenCompra o = orden(OrdenCompra.AUTORIZADA, 24);
            mvc.perform(recibir(o, "24")).andExpect(flash().attribute("ok", "Ingreso registrado correctamente"));
            assertThat(stockDe(cerveza)).isEqualTo(64);
            assertThat(ordenes.findById(o.getIdOrden()).orElseThrow().getEstado()).isEqualTo(OrdenCompra.RECIBIDA);
            assertThat(movimientos.count()).isEqualTo(1);
        }
    }

    @Nested
    class RegistrarReclamo {

        MockHttpServletRequestBuilder reclamar(OrdenCompra o) {
            return post("/abastecimiento/reclamo").sessionAttr("usuario", almacen)
                    .param("idOrden", o.getIdOrden().toString()).param("tipo", "Cantidad incompleta")
                    .param("descripcion", "Llegaron 20 de 24");
        }

        @Test
        void camposVacios() throws Exception {
            OrdenCompra o = orden(OrdenCompra.AUTORIZADA, 24);
            mvc.perform(post("/abastecimiento/reclamo").sessionAttr("usuario", almacen)
                            .param("idOrden", o.getIdOrden().toString()))
                    .andExpect(content().string(containsString("Complete todos los campos")));
        }

        @Test
        void registraUnoPorIngreso() throws Exception {
            OrdenCompra o = orden(OrdenCompra.AUTORIZADA, 24);
            mvc.perform(reclamar(o)).andExpect(flash().attribute("ok", "Reclamo registrado correctamente"));
            mvc.perform(reclamar(o)).andExpect(flash().attribute("error", "Ya existe un reclamo para este producto"));
            assertThat(reclamos.count()).isEqualTo(1);
        }
    }

    @Nested
    class ConsultarOrdenDeCompra {

        @Test
        void sinCodigoNiFechas() throws Exception {
            mvc.perform(post("/abastecimiento/ordenes").sessionAttr("usuario", almacen))
                    .andExpect(flash().attribute("error", "Ingrese el código y las fechas de inicio y fin"));
        }

        @Test
        void porCodigo() throws Exception {
            OrdenCompra o = orden(OrdenCompra.PENDIENTE, 10);
            mvc.perform(post("/abastecimiento/ordenes").sessionAttr("usuario", general).param("codigo", o.getCodigo()))
                    .andExpect(content().string(containsString(o.getCodigo())))
                    .andExpect(content().string(containsString("Distribuidora Andina")));
        }

        @Test
        void sinResultadosEnLasFechas() throws Exception {
            orden(OrdenCompra.PENDIENTE, 10);
            mvc.perform(post("/abastecimiento/ordenes").sessionAttr("usuario", almacen)
                            .param("fechaInicio", "2020-01-01").param("fechaFin", "2020-01-31"))
                    .andExpect(flash().attribute("error", "No se encontraron órdenes de compra"));
        }
    }

    @Nested
    class RegistrarMovimientoDeAlmacen {

        MockHttpServletRequestBuilder mover(String tipo, String cantidad) {
            return post("/abastecimiento/movimiento").sessionAttr("usuario", almacen)
                    .param("idProducto", vodka.getIdProducto().toString()).param("tipo", tipo)
                    .param("cantidad", cantidad).param("motivo", "Prueba");
        }

        @Test
        void camposVacios() throws Exception {
            mvc.perform(post("/abastecimiento/movimiento").sessionAttr("usuario", almacen))
                    .andExpect(content().string(containsString("Complete todos los campos")));
        }

        @Test
        void cantidadMayorACero() throws Exception {
            mvc.perform(mover("Entrada", "0")).andExpect(flash().attribute("error", "La cantidad debe ser mayor a cero"));
        }

        @Test
        void salidaSinStockSuficiente() throws Exception {
            mvc.perform(mover("Salida", "16")).andExpect(flash().attribute("error", "Stock insuficiente"));
            assertThat(stockDe(vodka)).isEqualTo(15);
        }

        @Test
        void salidaYEntradaActualizanElStock() throws Exception {
            mvc.perform(mover("Salida", "5")).andExpect(flash().attribute("ok", "Movimiento registrado correctamente"));
            mvc.perform(mover("Entrada", "2")).andExpect(flash().attribute("ok", "Movimiento registrado correctamente"));
            assertThat(stockDe(vodka)).isEqualTo(12);
        }
    }
}
