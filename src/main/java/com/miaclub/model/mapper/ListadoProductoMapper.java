package com.miaclub.model.mapper;

import com.miaclub.model.dto.CantidadProductoDTO;
import com.miaclub.model.entity.ListadoProducto;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class ListadoProductoMapper {

    /** Cuadro combinado "Producto": id -> nombre (stock). */
    public Map<Long, String> aOpciones(List<ListadoProducto> productos) {
        Map<Long, String> opciones = new LinkedHashMap<>();
        productos.forEach(p -> opciones.put(p.getIdProducto(), p.getNombre() + " (stock " + p.getStockActual() + ")"));
        return opciones;
    }

    /** Filas vacías de la grilla "Detalle de compra": una por producto. */
    public List<CantidadProductoDTO> aFilas(List<ListadoProducto> productos) {
        return productos.stream().map(p -> new CantidadProductoDTO(p.getIdProducto(), null)).toList();
    }
}
