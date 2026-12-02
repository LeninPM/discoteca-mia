package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/** Entrada o salida de un producto (clase MovimientoAlmacen del diagrama de clases). */
@Entity
@Table(name = "tblMovimientoAlmacen")
@Getter
@Setter
public class MovimientoAlmacen {

    public static final String ENTRADA = "Entrada";
    public static final String SALIDA = "Salida";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMovimiento;

    private Long idProducto;
    private String tipo;
    private Integer cantidad;
    private LocalDateTime fecha;
    private String motivo;
    /** Orden de compra, si el movimiento es un Registrar Ingreso de Producto. */
    private Long idOrden;
}
