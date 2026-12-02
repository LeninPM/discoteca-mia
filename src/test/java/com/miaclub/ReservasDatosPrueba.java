package com.miaclub;

import com.miaclub.model.entity.ComprobanteAdelanto;
import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.MesaBox;
import com.miaclub.model.entity.Usuario;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Objetos de prueba del módulo Reservas (sin guardar). */
final class ReservasDatosPrueba {

    private ReservasDatosPrueba() { }

    static Usuario encargado() {
        Usuario u = new Usuario();
        u.setNombres("Ana");
        u.setCorreo("ana@miaclub.test");
        u.setRol("Encargado de Reservas");
        return u;
    }

    static Usuario adminEventos() {
        Usuario u = new Usuario();
        u.setNombres("Eva");
        u.setCorreo("eva@miaclub.test");
        u.setRol("Administrador de Eventos");
        return u;
    }

    static com.miaclub.model.entity.Promotor promotor(String nombres) {
        com.miaclub.model.entity.Promotor p = new com.miaclub.model.entity.Promotor();
        p.setNombres(nombres);
        return p;
    }

    static com.miaclub.model.entity.CampanaPromocional campana() {
        com.miaclub.model.entity.CampanaPromocional c = new com.miaclub.model.entity.CampanaPromocional();
        c.setNombre("Verano");
        c.setFechaInicio(LocalDate.now());
        return c;
    }

    static EventoTematico evento(String nombre) {
        EventoTematico e = new EventoTematico();
        e.setNombre(nombre);
        e.setFecha(LocalDate.now().plusDays(5));
        e.setEstado("Publicado");
        return e;
    }

    static MesaBox mesa(int capacidad, String estado) {
        MesaBox m = new MesaBox();
        m.setTipo("Mesa");
        m.setUbicacion("Zona central");
        m.setCapacidad(capacidad);
        m.setEstado(estado);
        return m;
    }

    static ComprobanteAdelanto abono() {
        ComprobanteAdelanto a = new ComprobanteAdelanto();
        a.setMonto(new BigDecimal("100"));
        a.setMedioPago("Efectivo");
        a.setFecha(LocalDateTime.now());
        return a;
    }
}
