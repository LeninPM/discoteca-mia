package com.miaclub;

import com.miaclub.model.entity.BoletoAcceso;
import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.ListadoPromotores;
import com.miaclub.model.entity.PresupuestoEvento;
import com.miaclub.model.repository.IBoletoAccesoRepository;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IListadoPromotoresRepository;
import com.miaclub.model.repository.IPresupuestoEventoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Hallazgos de la revisión de Codex (02/12) en Eventos y Control de Acceso: dos usuarios haciendo lo mismo a la vez.
 * Cada prueba simula a "dos personas" que leyeron el mismo dato antes de que la otra guardara.
 */
@SpringBootTest
class ConcurrenciaEventosYAccesoTest {

    @Autowired IBoletoAccesoRepository boletos;
    @Autowired IPresupuestoEventoRepository presupuestos;
    @Autowired IListadoPromotoresRepository asignaciones;
    @Autowired IEventoTematicoRepository eventos;

    @BeforeEach
    void limpiar() {
        boletos.deleteAll();
        presupuestos.deleteAll();
        asignaciones.deleteAll();
    }

    @Test
    void elMismoBoletoNoRegistraDosIngresos() {   // dos guardias escanean el mismo QR
        BoletoAcceso b = new BoletoAcceso();
        b.setCodigoQR("QR-DOBLE");
        b.setIdEvento(1L);
        b.setEstado(BoletoAcceso.VIGENTE);
        b = boletos.save(b);
        BoletoAcceso guardia1 = boletos.findById(b.getIdBoleto()).orElseThrow();
        BoletoAcceso guardia2 = boletos.findById(b.getIdBoleto()).orElseThrow();
        guardia1.setEstado(BoletoAcceso.UTILIZADO);
        boletos.save(guardia1);
        guardia2.setEstado(BoletoAcceso.UTILIZADO);
        assertThatThrownBy(() -> boletos.save(guardia2)).isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }

    @Test
    void unSoloPresupuestoPorEventoYSinCambiosPerdidos() {
        PresupuestoEvento p = presupuestos.save(presupuesto(10L));
        assertThatThrownBy(() -> presupuestos.saveAndFlush(presupuesto(10L)))   // doble envío del registro
                .isInstanceOf(DataIntegrityViolationException.class);
        PresupuestoEvento usuario1 = presupuestos.findById(p.getIdPresupuesto()).orElseThrow();
        PresupuestoEvento usuario2 = presupuestos.findById(p.getIdPresupuesto()).orElseThrow();
        usuario1.setMontoTotal(new BigDecimal("900"));
        presupuestos.save(usuario1);
        usuario2.setMontoTotal(new BigDecimal("700"));
        assertThatThrownBy(() -> presupuestos.save(usuario2)).isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }

    @Test
    void elMismoPromotorNoSeAsignaDosVecesAlEvento() {
        asignaciones.saveAndFlush(asignacion(20L, 5L));
        assertThatThrownBy(() -> asignaciones.saveAndFlush(asignacion(20L, 5L)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void elMismoEventoNoSeRegistraDosVeces() {   // mismo nombre y fecha a la vez
        LocalDate fecha = LocalDate.now().plusDays(30);
        eventos.saveAndFlush(evento("Evento Unico Concurrencia", fecha));
        assertThatThrownBy(() -> eventos.saveAndFlush(evento("Evento Unico Concurrencia", fecha)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private PresupuestoEvento presupuesto(Long idEvento) {
        PresupuestoEvento p = new PresupuestoEvento();
        p.setIdEvento(idEvento);
        p.setMontoTotal(new BigDecimal("500"));
        p.setDetalle("Sonido: 500");
        p.setEstado("Pendiente");
        return p;
    }

    private ListadoPromotores asignacion(Long idEvento, Long idPromotor) {
        ListadoPromotores a = new ListadoPromotores();
        a.setIdEvento(idEvento);
        a.setIdPromotor(idPromotor);
        a.setFechaAsignacion(LocalDate.now());
        return a;
    }

    private EventoTematico evento(String nombre, LocalDate fecha) {
        EventoTematico e = new EventoTematico();
        e.setNombre(nombre);
        e.setFecha(fecha);
        e.setEstado("Programado");
        return e;
    }
}
