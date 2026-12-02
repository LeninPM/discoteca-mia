package com.miaclub.model.evento;

/**
 * Evento que publica un servicio cuando registra o actualiza datos (patrón Observer).
 * El servicio no sabe quién lo escucha.
 */
public record OperacionRealizadaEvent(String operacion, String usuario, String detalle) {
}
