package com.miaclub.strategy;

/** Respuesta de la entidad financiera (DAS: autorizada, rechazada o sin respuesta). */
public record ResultadoPago(Respuesta respuesta, String numeroOperacion, String detalle) {

    public enum Respuesta { AUTORIZADA, RECHAZADA, SIN_RESPUESTA }

    public boolean autorizado() {
        return respuesta == Respuesta.AUTORIZADA;
    }
}
