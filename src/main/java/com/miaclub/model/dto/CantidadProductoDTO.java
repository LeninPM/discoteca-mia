package com.miaclub.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Una fila de grilla con producto y cantidad ("Detalle de compra", columna "Recibido"). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CantidadProductoDTO implements java.io.Serializable {   // el pedido en curso se guarda en la sesión

    private Long idProducto;
    private Integer cantidad;
}
