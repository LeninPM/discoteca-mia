package com.miaclub.strategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.security.SecureRandom;

/** Transferencia bancaria, Yape o Plin. [verificar] Entidad financiera SIMULADA: siempre autoriza. */
@Component
public class PagoTransferencia implements MetodoPagoStrategy {

    private final SecureRandom aleatorio = new SecureRandom();

    @Override
    public String tipo() {
        return "Transferencia / Yape / Plin";
    }

    @Override
    public ResultadoPago procesar(BigDecimal monto) {
        String operacion = String.format("%08d", aleatorio.nextInt(100_000_000));
        return new ResultadoPago(ResultadoPago.Respuesta.AUTORIZADA, operacion,
                "Transferencia por S/ " + monto + ", operación " + operacion);
    }
}
