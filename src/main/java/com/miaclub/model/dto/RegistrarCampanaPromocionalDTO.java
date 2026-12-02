package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Datos del formulario "Registrar campaña promocional". */
@Getter
@Setter
public class RegistrarCampanaPromocionalDTO {

    @NotBlank(message = "Complete todos los campos")
    private String nombre;

    @NotNull(message = "Complete todos los campos")
    private Long idEvento;

    @NotNull(message = "Complete todos los campos")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaInicio;

    @NotNull(message = "Complete todos los campos")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaFin;

    @NotNull(message = "Complete todos los campos")
    private BigDecimal descuento;

    @NotNull(message = "Complete todos los campos")
    private BigDecimal comisionPorPromotor;
}
