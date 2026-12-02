package com.miaclub.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Una fila de la grilla "Conceptos" del presupuesto. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConceptoPresupuestoDTO {

    private String concepto;
    private BigDecimal monto;

    public boolean estaVacia() {
        return (concepto == null || concepto.isBlank()) && monto == null;
    }

    public boolean estaCompleta() {
        return concepto != null && !concepto.isBlank() && monto != null;
    }
}
