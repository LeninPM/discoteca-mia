package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Datos del formulario "Registrar evento temático". */
@Getter
@Setter
public class RegistrarEventoTematicoDTO {

    @NotBlank(message = "Complete todos los campos")
    private String nombre;

    @NotBlank(message = "Complete todos los campos")
    private String tematica;

    @NotNull(message = "Complete todos los campos")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;

    @NotNull(message = "Complete todos los campos")
    private BigDecimal precioEntrada;
}
