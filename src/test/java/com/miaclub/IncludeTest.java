package com.miaclub;

import com.miaclub.model.entity.ComprobanteAdelanto;
import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.ListadoProducto;
import com.miaclub.model.entity.MesaBox;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.repository.IComprobanteAdelantoRepository;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IListadoProductoRepository;
import com.miaclub.model.repository.IMesaBoxRepository;
import com.miaclub.model.repository.IReservaBoxRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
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
    @Autowired IListadoProductoRepository productos;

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
    void registrarReservaTieneSusTresIncludesEnElMismoFormulario() throws Exception {
        mvc.perform(post("/reservas/registrar/disponibilidad").sessionAttr("usuario", encargado())
                        .param("idEvento", evento.getIdEvento().toString()))
                .andExpect(content().string(containsString("Consultar disponibilidad")))   // Consultar Disponibilidad
                .andExpect(content().string(containsString("name=\"idMesaBox\"")))
                .andExpect(content().string(containsString("Medio de pago")));             // Registrar Abono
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

    // ---------- Includes de los demás módulos: botón que abre el CUS incluido y dato devuelto ----------

    private Usuario con(String rol) {
        Usuario u = encargado();
        u.setRol(rol);
        return u;
    }

    private String elegido(Long id) {
        return "value=\"" + id + "\" selected=\"selected\"";
    }

    @Test
    void asignacionDePromotoresAbreLaListaYRecibeElEvento() throws Exception {
        Usuario eventosAdm = con("Administrador de Eventos");
        mvc.perform(get("/eventos/asignacion").sessionAttr("usuario", eventosAdm))
                .andExpect(content().string(containsString("/eventos/promotores?volver=asignacion")));
        mvc.perform(get("/eventos/promotores").sessionAttr("usuario", eventosAdm).param("volver", "asignacion"))
                .andExpect(content().string(containsString("name=\"volver\" value=\"asignacion\"")));
        mvc.perform(get("/eventos/asignacion").sessionAttr("usuario", eventosAdm).param("idEvento", evento.getIdEvento().toString()))
                .andExpect(content().string(containsString(elegido(evento.getIdEvento()))));
    }

    @Test
    void registrarEventoOfreceSuExtendActualizarEstado() throws Exception {
        mvc.perform(get("/eventos/registrar").sessionAttr("usuario", con("Administrador de Eventos")))
                .andExpect(content().string(containsString("href=\"/eventos/lista\"")));
    }

    @Test
    void comisionesAbreRegistroDeAccesoYLiquidacionAbreComisiones() throws Exception {
        Usuario eventosAdm = con("Administrador de Eventos");
        mvc.perform(get("/campanas/comisiones").sessionAttr("usuario", eventosAdm))
                .andExpect(content().string(containsString("/campanas/registro-acceso?volver=comisiones")));
        mvc.perform(get("/campanas/comisiones").sessionAttr("usuario", eventosAdm).param("idEvento", evento.getIdEvento().toString()))
                .andExpect(content().string(containsString(elegido(evento.getIdEvento()))));
        mvc.perform(get("/campanas/liquidacion").sessionAttr("usuario", eventosAdm))
                .andExpect(content().string(containsString("/campanas/comisiones?volver=liquidacion")));
        mvc.perform(get("/campanas/liquidacion").sessionAttr("usuario", eventosAdm).param("idEvento", evento.getIdEvento().toString()))
                .andExpect(content().string(containsString(elegido(evento.getIdEvento()))));
    }

    @Test
    void ordenDeCompraAbreConsultarStockYRecibeLosProductos() throws Exception {
        ListadoProducto hielo = new ListadoProducto();
        hielo.setNombre("Hielo de prueba");
        hielo.setCategoria("Insumo");
        hielo.setPrecio(new BigDecimal("6.00"));
        hielo.setStockActual(5);
        hielo.setStockMinimo(20);
        hielo = productos.save(hielo);
        Usuario almacen = con("Encargado de Almacén");
        mvc.perform(get("/abastecimiento/orden").sessionAttr("usuario", almacen))
                .andExpect(content().string(containsString("/abastecimiento/stock?volver=orden")));
        mvc.perform(get("/abastecimiento/orden").sessionAttr("usuario", almacen).param("productos", hielo.getIdProducto().toString()))
                .andExpect(content().string(containsString("value=\"15\"")));   // sugiere 20 - 5
        productos.delete(hielo);
    }

    @Test
    void autorizarEIngresoAbrenConsultarOrdenYElIngresoOfreceElReclamo() throws Exception {
        mvc.perform(get("/abastecimiento/orden/actualizar").sessionAttr("usuario", con("Administrador General")))
                .andExpect(content().string(containsString("/abastecimiento/ordenes?volver=autorizar")));
        mvc.perform(get("/abastecimiento/ingreso-producto").sessionAttr("usuario", con("Encargado de Almacén")))
                .andExpect(content().string(containsString("/abastecimiento/ordenes?volver=ingreso")))
                .andExpect(content().string(containsString("href=\"/abastecimiento/reclamo\"")));
    }

    @Test
    void comandaAbreElCatalogoYActualizarComandaAbreTransaccionYComprobante() throws Exception {
        mvc.perform(get("/comanda/formulario").sessionAttr("usuario", con("Bartender")))
                .andExpect(content().string(containsString("/comanda/catalogo?volver=comanda")));
        mvc.perform(get("/comanda/transaccion").sessionAttr("usuario", con("Cajero")).param("volver", "liquidar"))
                .andExpect(content().string(containsString("name=\"volver\" value=\"liquidar\"")));
        mvc.perform(get("/comanda/comprobante").sessionAttr("usuario", con("Cajero")).param("volver", "liquidar"))
                .andExpect(content().string(containsString("name=\"volver\" value=\"liquidar\"")));
    }
}
