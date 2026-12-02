package com.miaclub.strategy;

import java.math.BigDecimal;

/**
 * Patrón Strategy: cada medio de pago se procesa a su manera.
 * Para agregar un medio nuevo se crea otra clase @Component; no se toca el servicio.
 * Lo usan Registrar Abono, Registrar Transacción, Actualizar Comanda y Registrar Pago de Comisión.
 */
public interface MetodoPagoStrategy {

    /** Texto que se muestra en el cuadro combinado "Medio de pago" / "Método de pago". */
    String tipo();

    /** Envía el pago a la entidad financiera y devuelve su respuesta. */
    ResultadoPago procesar(BigDecimal monto);
}
