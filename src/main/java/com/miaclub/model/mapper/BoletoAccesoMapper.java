package com.miaclub.model.mapper;

import org.springframework.stereotype.Component;

/** Normaliza lo que se escanea o escribe en "Código" y "Boleto/DNI". */
@Component
public class BoletoAccesoMapper {

    public String aCodigo(String texto) {
        return texto.trim().toUpperCase();
    }

    public boolean esDni(String texto) {
        return texto.trim().matches("\\d{8}");
    }
}
