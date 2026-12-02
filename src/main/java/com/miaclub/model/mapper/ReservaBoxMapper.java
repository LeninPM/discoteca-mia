package com.miaclub.model.mapper;

import com.miaclub.model.dto.RegistrarReservaDTO;
import com.miaclub.model.entity.ReservaBox;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ReservaBoxMapper {

    public ReservaBox aEntidad(RegistrarReservaDTO dto) {
        ReservaBox reserva = new ReservaBox();
        reserva.setIdEvento(dto.getIdEvento());
        reserva.setIdMesaBox(dto.getIdMesaBox());
        reserva.setIdComprobante(dto.getIdComprobante());
        reserva.setNombreCliente(dto.getNombreCliente().trim());
        reserva.setDniCliente(dto.getDniCliente().trim());
        reserva.setCelularCliente(dto.getCelularCliente().trim());
        reserva.setNumeroPersonas(dto.getNumeroPersonas());
        reserva.setFechaReserva(LocalDateTime.now());
        reserva.setEstado("Confirmada");   // [verificar] estado inicial
        return reserva;
    }
}
