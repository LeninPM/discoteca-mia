package com.miaclub.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/** Datos del formulario de Actualizar Liquidación (liquidación elegida en la grilla "Liquidaciones"). */
@Getter
@Setter
public class ActualizarLiquidacionDTO {

    @NotNull(message = "Complete todos los campos")
    private Long idLiquidacion;

    @NotNull(message = "Complete todos los campos")
    private Integer cantidadIngresos;

    @NotNull(message = "Complete todos los campos")
    private BigDecimal montoComision;
}
