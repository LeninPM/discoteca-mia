package com.miaclub.model.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Criterios de Consultar Orden de Compra: el código, o la fecha de inicio y la de fin. */
@Getter
@Setter
public class ConsultarOrdenDeCompraDTO {

    private String codigo;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaInicio;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaFin;
}
