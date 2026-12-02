package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/** Presupuesto de un evento (clase PresupuestoEvento del diagrama de clases). */
@Entity
@Table(name = "tblPresupuestoEvento")
@Getter
@Setter
public class PresupuestoEvento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPresupuesto;

    private Long idEvento;
    private BigDecimal montoTotal;

    /** Grilla "Conceptos": una línea por concepto, "concepto: monto". */
    @Column(length = 2000)
    private String detalle;

    /** Pendiente o Aprobado. [verificar] Ningún CUS aprueba presupuestos todavía. */
    private String estado;
}
