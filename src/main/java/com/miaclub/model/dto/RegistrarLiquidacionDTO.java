package com.miaclub.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Datos del formulario "Registrar liquidación". */
@Getter
@Setter
public class RegistrarLiquidacionDTO {

    @NotNull(message = "Complete todos los campos")
    private Long idEvento;

    @NotNull(message = "Complete todos los campos")
    private Long idPromotor;
}
