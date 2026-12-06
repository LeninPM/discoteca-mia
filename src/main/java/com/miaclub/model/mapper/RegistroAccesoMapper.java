package com.miaclub.model.mapper;

import com.miaclub.model.dto.ConsultarRegistroDeAccesoDTO;
import com.miaclub.model.entity.BoletoAcceso;
import com.miaclub.model.entity.RegistroAcceso;
import com.miaclub.model.entity.RegistroInvitados;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
public class RegistroAccesoMapper {

    /** Consultar Registro de Acceso: promotor vacío = ingresos de todos. */
    public Long promotorBuscado(ConsultarRegistroDeAccesoDTO dto) {
        return dto.getIdPromotor();
    }

    /** Registrar Ingreso de Aforo. invitado puede ser null si el cliente no está en ningún padrón. */
    public RegistroAcceso aIngreso(BoletoAcceso boleto, RegistroInvitados invitado, long aforoActual) {
        RegistroAcceso ingreso = new RegistroAcceso();
        ingreso.setIdEvento(boleto.getIdEvento());
        ingreso.setIdInvitado(invitado == null ? null : invitado.getIdInvitado());
        ingreso.setDni(boleto.getDniCliente());
        ingreso.setNombreCliente(boleto.getNombreCliente());
        ingreso.setFechaHoraIngreso(LocalDateTime.now(ZoneId.of("America/Lima")));
        ingreso.setAforoActual((int) aforoActual);
        return ingreso;
    }
}
