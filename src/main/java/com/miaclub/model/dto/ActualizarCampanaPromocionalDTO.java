package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Datos del formulario de Actualizar Campaña Promocional (nombre, fechas y descuento). */
@Getter
@Setter
public class ActualizarCampanaPromocionalDTO {

    @NotNull(message = "Complete todos los campos")
    private Long idCampana;

    @NotBlank(message = "Complete todos los campos")
    private String nombre;

    @NotNull(message = "Complete todos los campos")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaInicio;

    @NotNull(message = "Complete todos los campos")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaFin;

    @NotNull(message = "Complete todos los campos")
    private BigDecimal descuento;
}
