package com.miaclub.model.entity;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Una fila de la grilla "Detalle de compra": producto y cantidad pedida. */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LineaOrdenCompra {

    private Long idProducto;
    private Integer cantidad;
}
