package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/** Datos del formulario "Registrar abono" (DAS v6: Monto y Medio de pago). */
@Getter
@Setter
public class RegistrarAbonoDTO {

    @NotNull(message = "Complete todos los campos")
    private BigDecimal monto;

    @NotBlank(message = "Complete todos los campos")
    private String medioPago;
}
