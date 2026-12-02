package com.miaclub.strategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** En efectivo no interviene la entidad financiera: siempre queda autorizado. */
@Component
public class PagoEfectivo implements MetodoPagoStrategy {

    @Override
    public String tipo() {
        return "Efectivo";
    }

    @Override
    public ResultadoPago procesar(BigDecimal monto) {
        return new ResultadoPago(ResultadoPago.Respuesta.AUTORIZADA, null, "Pago en efectivo por S/ " + monto);
    }
}
