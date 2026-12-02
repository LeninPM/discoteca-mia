package com.miaclub.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Datos del formulario "Registrar presupuesto". */
@Getter
@Setter
public class RegistrarPresupuestoDTO {

    /** Filas de la grilla "Conceptos" (sin JavaScript se muestran filas fijas). */
    public static final int FILAS = 5;

    @NotNull(message = "Agregue al menos un concepto y el monto")
    private Long idEvento;

    @NotNull(message = "Agregue al menos un concepto y el monto")
    private BigDecimal montoTotal;

    private List<ConceptoPresupuestoDTO> conceptos = filasVacias();

    public static List<ConceptoPresupuestoDTO> filasVacias() {
        List<ConceptoPresupuestoDTO> filas = new ArrayList<>();
        for (int i = 0; i < FILAS; i++) {
            filas.add(new ConceptoPresupuestoDTO());
        }
        return filas;
    }
}
