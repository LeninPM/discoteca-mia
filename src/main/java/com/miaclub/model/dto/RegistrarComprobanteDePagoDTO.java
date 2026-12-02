package com.miaclub.model.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * Datos del formulario "Registrar comprobante de pago". Las reglas (documento de 8 u 11 dígitos y
 * comanda con pago registrado) se revisan en el servicio, en el orden del DAS.
 */
@Getter
@Setter
public class RegistrarComprobanteDePagoDTO {

    /** [verificar] No está en el DAS, pero se necesita para "¿Comanda con pago registrado?". */
    private Long idComanda;

    /** Boleta o Factura. */
    private String tipo;

    /** DNI o RUC. */
    private String documento;
}
