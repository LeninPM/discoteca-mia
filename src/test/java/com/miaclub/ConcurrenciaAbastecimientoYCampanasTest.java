package com.miaclub;

import com.miaclub.model.entity.*;
import com.miaclub.model.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static com.miaclub.ReservasDatosPrueba.evento;
import static com.miaclub.ReservasDatosPrueba.promotor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;

/**
 * Hallazgos de la revisión de Codex (02/12): dos usuarios haciendo lo mismo a la vez en Abastecimiento y Campañas.
 * Cada prueba simula a "dos personas" que leyeron el mismo dato antes de que la otra guardara.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ConcurrenciaAbastecimientoYCampanasTest {

    @Autowired MockMvc mvc;
    @Autowired IOrdenCompraRepository ordenes;
    @Autowired IReclamoRepository reclamos;
    @Autowired ILiquidacionComisionRepository liquidaciones;
    @Autowired IPromotorRepository promotores;
    @Autowired IRegistroInvitadosRepository invitados;
    @Autowired IEventoTematicoRepository eventos;

    @BeforeEach
    void limpiar() {
        reclamos.deleteAll();
        ordenes.deleteAll();
        liquidaciones.deleteAll();
        invitados.deleteAll();
        promotores.deleteAll();
    }

    OrdenCompra orden(String estado) {
        OrdenCompra o = new OrdenCompra();
        o.setIdProveedor(1L);
        o.setFecha(LocalDate.now());
        o.setTotal(BigDecimal.TEN);
        o.setEstado(estado);
        o.getDetalle().add(new LineaOrdenCompra(1L, 24));
        return ordenes.save(o);
    }

    @Test
    void laMismaOrdenNoSeRecibeDosVeces() {   // Abastecimiento 1: el stock se sumaba dos veces
        OrdenCompra o = orden(OrdenCompra.AUTORIZADA);
        OrdenCompra recepcion1 = ordenes.findById(o.getIdOrden()).orElseThrow();
        OrdenCompra recepcion2 = ordenes.findById(o.getIdOrden()).orElseThrow();
        recepcion1.setEstado(OrdenCompra.RECIBIDA);
        ordenes.save(recepcion1);
        recepcion2.setEstado(OrdenCompra.RECIBIDA);
        assertThatThrownBy(() -> ordenes.save(recepcion2)).isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }

    @Test
    void laMismaOrdenNoSeAutorizaYRechazaALaVez() {   // Abastecimiento 2
        OrdenCompra o = orden(OrdenCompra.PENDIENTE);
        OrdenCompra pestana1 = ordenes.findById(o.getIdOrden()).orElseThrow();
        OrdenCompra pestana2 = ordenes.findById(o.getIdOrden()).orElseThrow();
        pestana1.setEstado(OrdenCompra.AUTORIZADA);
        ordenes.save(pestana1);
        pestana2.setEstado(OrdenCompra.RECHAZADA);
        assertThatThrownBy(() -> ordenes.save(pestana2)).isInstanceOf(ObjectOptimisticLockingFailureException.class);
        assertThat(ordenes.findById(o.getIdOrden()).orElseThrow().getEstado()).isEqualTo(OrdenCompra.AUTORIZADA);
    }

    @Test
    void unSoloReclamoPorOrdenAunqueLleguenDosALaVez() {   // Abastecimiento 3: lo garantiza la base
        OrdenCompra o = orden(OrdenCompra.AUTORIZADA);
        reclamos.saveAndFlush(reclamo(o.getIdOrden()));
        assertThatThrownBy(() -> reclamos.saveAndFlush(reclamo(o.getIdOrden())))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void laMismaLiquidacionNoSePagaDosVeces() {   // Campañas 1 y 4: pago o liquidación doble
        LiquidacionComision l = new LiquidacionComision();
        l.setIdEvento(1L);
        l.setIdPromotor(1L);
        l.setMontoComision(BigDecimal.TEN);
        l.setEstado(LiquidacionComision.PENDIENTE);
        l = liquidaciones.save(l);
        LiquidacionComision clic1 = liquidaciones.findById(l.getIdLiquidacion()).orElseThrow();
        LiquidacionComision clic2 = liquidaciones.findById(l.getIdLiquidacion()).orElseThrow();
        clic1.setEstado(LiquidacionComision.PAGADA);
        liquidaciones.save(clic1);
        clic2.setEstado(LiquidacionComision.PAGADA);
        assertThatThrownBy(() -> liquidaciones.save(clic2)).isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }

    @Test
    void cadaInvitadoSubeLaVersionDelPromotorYElDniNoSeRepite() throws Exception {   // Campañas 2: cupo del padrón
        EventoTematico salsa = eventos.save(evento("Noche Cupo"));
        Promotor p = promotor("Daniela");
        p.setIdUsuario(901L);
        p = promotores.save(p);
        long antes = p.getVersion();
        Usuario sesion = new Usuario();
        sesion.setIdUsuario(901L);
        sesion.setCorreo("promo@miaclub.test");
        sesion.setRol("Promotor");
        mvc.perform(post("/campanas/padron").sessionAttr("usuario", sesion)
                        .param("idEvento", salsa.getIdEvento().toString()).param("nombreCompleto", "Carlos")
                        .param("dni", "12345678").param("fechaNacimiento", "1995-01-01"))
                .andExpect(flash().attribute("ok", "Invitado registrado correctamente"));
        // si no subiera, dos registros simultáneos con un solo cupo libre no chocarían entre sí
        assertThat(promotores.findById(p.getIdPromotor()).orElseThrow().getVersion()).isGreaterThan(antes);
        // y la base no acepta el mismo DNI dos veces en el mismo evento
        RegistroInvitados repetido = new RegistroInvitados();
        repetido.setIdEvento(salsa.getIdEvento());
        repetido.setDni("12345678");
        assertThatThrownBy(() -> invitados.saveAndFlush(repetido)).isInstanceOf(DataIntegrityViolationException.class);
    }

    private Reclamo reclamo(Long idOrden) {
        Reclamo r = new Reclamo();
        r.setIdOrden(idOrden);
        r.setTipo("Otro");
        r.setDescripcion("prueba");
        return r;
    }
}
