package com.miaclub.model.mapper;

import com.miaclub.model.dto.CantidadProductoDTO;
import com.miaclub.model.entity.ComandaPedido;
import com.miaclub.model.entity.LineaComanda;
import com.miaclub.model.entity.ListadoProducto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
public class ComandaPedidoMapper {

    /** Calcular total del pedido y armar la comanda con el precio actual de cada producto. */
    public ComandaPedido aEntidad(Long idMesaBox, List<CantidadProductoDTO> pedido, Map<Long, ListadoProducto> productos) {
        ComandaPedido comanda = new ComandaPedido();
        comanda.setIdMesaBox(idMesaBox);
        comanda.setFechaHora(LocalDateTime.now());
        comanda.setEstado(ComandaPedido.PENDIENTE);
        BigDecimal total = BigDecimal.ZERO;
        for (CantidadProductoDTO linea : pedido) {
            BigDecimal precio = productos.get(linea.getIdProducto()).getPrecio();
            comanda.getDetalle().add(new LineaComanda(linea.getIdProducto(), linea.getCantidad(), precio));
            total = total.add(precio.multiply(BigDecimal.valueOf(linea.getCantidad())));
        }
        comanda.setTotal(total);
        return comanda;
    }
}
