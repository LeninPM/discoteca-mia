package com.miaclub.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Criterios del formulario "Log de auditoría". El usuario es opcional (vacío = todos). */
@Getter
@Setter
public class ConsultarLogDeAuditoriaDTO {

    @NotNull(message = "Ingrese el rango de fechas")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaInicio;

    @NotNull(message = "Ingrese el rango de fechas")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaFin;

    private String usuario;
}
