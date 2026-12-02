package com.miaclub.model.exception;

/** Error de una regla de negocio de los DAS. Su mensaje es el que se muestra en pantalla. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
