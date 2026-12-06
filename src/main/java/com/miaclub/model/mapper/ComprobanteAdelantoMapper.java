package com.miaclub.model.mapper;

import com.miaclub.model.dto.RegistrarAbonoDTO;
import com.miaclub.model.entity.ComprobanteAdelanto;
import com.miaclub.strategy.ResultadoPago;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;

/** Convierte DTO en entidad, para que el servicio solo tenga reglas de negocio. */
@Component
public class ComprobanteAdelantoMapper {

    public ComprobanteAdelanto aEntidad(RegistrarAbonoDTO dto, ResultadoPago resultado) {
        ComprobanteAdelanto abono = new ComprobanteAdelanto();
        abono.setMonto(dto.getMonto());
        abono.setMedioPago(dto.getMedioPago());
        abono.setNumeroOperacion(resultado.numeroOperacion());
        abono.setFecha(LocalDateTime.now(ZoneId.of("America/Lima")));
        return abono;
    }

    /** Texto del cuadro combinado "Abono" en Registrar Reserva. */
    public String aDescripcion(ComprobanteAdelanto abono) {
        return "N.° " + abono.getIdComprobante() + " - S/ " + abono.getMonto() + " - " + abono.getMedioPago();
    }
}
