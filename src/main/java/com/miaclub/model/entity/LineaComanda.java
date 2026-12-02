package com.miaclub.model.entity;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Producto pedido en una comanda, con el precio del momento. */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LineaComanda {

    private Long idProducto;
    private Integer cantidad;
    private BigDecimal precioUnitario;
}
