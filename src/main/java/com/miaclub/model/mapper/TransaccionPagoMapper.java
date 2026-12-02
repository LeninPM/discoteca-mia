package com.miaclub.model.mapper;

import com.miaclub.model.entity.TransaccionPago;
import com.miaclub.strategy.ResultadoPago;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class TransaccionPagoMapper {

    public TransaccionPago aEntidad(Long idComanda, String medioPago, BigDecimal monto, ResultadoPago resultado) {
        TransaccionPago transaccion = new TransaccionPago();
        transaccion.setIdComanda(idComanda);
        transaccion.setMedioPago(medioPago);
        transaccion.setMonto(monto);
        transaccion.setCodigoAutorizacion(resultado.numeroOperacion());
        transaccion.setEstado("Autorizada");
        transaccion.setFecha(LocalDateTime.now());
        return transaccion;
    }
}
