package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/** Producto de barra (clase ListadoProductos del diagrama de clases). Lo usan Abastecimiento y Comanda. */
@Entity
@Table(name = "tblListadoProducto")
@Getter
@Setter
public class ListadoProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProducto;

    private String nombre;
    private String categoria;
    private BigDecimal precio;
    private Integer stockActual;
    private Integer stockMinimo;

    /** Bloqueo optimista: si dos usuarios descuentan stock a la vez, el segundo falla en vez de dejar stock negativo. */
    @Version
    private long version;

    /** ¿El stock está por debajo del mínimo? */
    public boolean bajoMinimo() {
        return stockActual < stockMinimo;
    }
}
