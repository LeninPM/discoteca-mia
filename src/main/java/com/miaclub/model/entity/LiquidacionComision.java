package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Comisión de un promotor en un evento (clase LiquidacionComision del diagrama de clases).
 * [verificar] Estados: "Por liquidar" (Registrar Comisiones) -> "Pendiente" (Registrar Liquidación) -> "Pagada" (Registrar Pago).
 */
@Entity
@Table(name = "tblLiquidacionComision")
@Getter
@Setter
public class LiquidacionComision {

    public static final String POR_LIQUIDAR = "Por liquidar";
    public static final String PENDIENTE = "Pendiente";
    public static final String PAGADA = "Pagada";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idLiquidacion;

    private Long idEvento;
    private Long idPromotor;
    private Integer cantidadIngresos;
    private BigDecimal montoComision;
    private LocalDate fechaCalculo;
    private LocalDate fechaLiquidacion;
    private LocalDate fechaPago;
    private String metodoPago;
    private String numeroOperacion;
    private String estado;

    /** Bloqueo optimista: la misma comisión no se puede liquidar ni pagar dos veces a la vez (doble clic). */
    @Version
    private long version;
}
