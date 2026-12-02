package com.miaclub.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/** Datos del formulario de Actualizar Presupuesto (presupuesto elegido en la grilla "Presupuestos"). */
@Getter
@Setter
public class ActualizarPresupuestoDTO {

    @NotNull(message = "Complete todos los campos")
    private Long idPresupuesto;

    @NotNull(message = "Complete todos los campos")
    private BigDecimal montoTotal;

    private List<ConceptoPresupuestoDTO> conceptos = RegistrarPresupuestoDTO.filasVacias();
}
