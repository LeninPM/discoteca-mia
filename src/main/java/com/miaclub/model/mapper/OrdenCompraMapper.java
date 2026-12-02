package com.miaclub.model.mapper;

import com.miaclub.model.dto.CantidadProductoDTO;
import com.miaclub.model.entity.LineaOrdenCompra;
import com.miaclub.model.entity.ListadoProducto;
import com.miaclub.model.entity.OrdenCompra;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Component
public class OrdenCompraMapper {

    /** pedidas: solo las filas con cantidad; productos: para calcular el total. */
    public OrdenCompra aEntidad(Long idProveedor, List<CantidadProductoDTO> pedidas, Map<Long, ListadoProducto> productos) {
        OrdenCompra orden = new OrdenCompra();
        orden.setIdProveedor(idProveedor);
        orden.setFecha(LocalDate.now());
        orden.setEstado(OrdenCompra.PENDIENTE);
        BigDecimal total = BigDecimal.ZERO;
        for (CantidadProductoDTO linea : pedidas) {
            orden.getDetalle().add(new LineaOrdenCompra(linea.getIdProducto(), linea.getCantidad()));
            // [verificar] el modelo no tiene precio de compra: se usa el precio del producto
            total = total.add(productos.get(linea.getIdProducto()).getPrecio().multiply(BigDecimal.valueOf(linea.getCantidad())));
        }
        orden.setTotal(total);
        return orden;
    }

    /** "OC-0007" o "7" -> 7; si no es un código válido, null. */
    public Long aIdOrden(String codigo) {
        String numeros = codigo.trim().toUpperCase().replace("OC-", "");
        return numeros.matches("\\d{1,9}") ? Long.valueOf(numeros) : null;
    }

    /** Filas de la grilla "Detalle" de Registrar Ingreso de Producto, con "Recibido" vacío. */
    public List<CantidadProductoDTO> aFilasRecibido(OrdenCompra orden) {
        return orden.getDetalle().stream().map(l -> new CantidadProductoDTO(l.getIdProducto(), null)).toList();
    }
}
