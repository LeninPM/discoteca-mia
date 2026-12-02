package com.miaclub.strategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.security.SecureRandom;

/** [verificar] Entidad financiera SIMULADA: siempre autoriza y devuelve un código de autorización de 6 dígitos. */
@Component
public class PagoTarjeta implements MetodoPagoStrategy {

    private final SecureRandom aleatorio = new SecureRandom();

    @Override
    public String tipo() {
        return "Tarjeta";
    }

    @Override
    public ResultadoPago procesar(BigDecimal monto) {
        String autorizacion = String.format("%06d", aleatorio.nextInt(1_000_000));
        return new ResultadoPago(ResultadoPago.Respuesta.AUTORIZADA, autorizacion,
                "Tarjeta por S/ " + monto + ", autorización " + autorizacion);
    }
}
