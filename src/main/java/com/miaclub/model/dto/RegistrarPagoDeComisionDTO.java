package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Datos del formulario de Registrar Pago de Comisión (liquidación elegida en la grilla "Liquidaciones"). */
@Getter
@Setter
public class RegistrarPagoDeComisionDTO {

    @NotNull(message = "Complete todos los campos")
    private Long idLiquidacion;

    @NotBlank(message = "Complete todos los campos")
    private String metodoPago;

    @NotBlank(message = "Complete todos los campos")
    private String numeroOperacion;
}
