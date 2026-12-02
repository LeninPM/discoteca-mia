package com.miaclub.model.service;

import com.miaclub.model.dto.CantidadProductoDTO;
import com.miaclub.model.dto.ConsultarStockDTO;
import com.miaclub.model.dto.RegistrarIngresoDeProductoDTO;
import com.miaclub.model.dto.RegistrarMovimientoDeAlmacenDTO;
import com.miaclub.model.entity.ListadoProducto;
import com.miaclub.model.entity.OrdenCompra;

import java.util.List;
import java.util.Map;

/** CUS Consultar Stock, Registrar Ingreso de Producto y Registrar Movimiento de Almacén. */
public interface IAlmacenService {

    List<String> listarCategorias();

    /** Grilla "Productos". */
    List<ListadoProducto> consultarStock(ConsultarStockDTO dto);

    /** Cuadro combinado "Producto": id -> nombre (stock). */
    Map<Long, String> listarProductos();

    Map<Long, ListadoProducto> productosPorId();

    /** Cuadro combinado "Orden de compra": órdenes que aún no se recibieron. */
    Map<Long, String> listarOrdenesPorRecibir();

    OrdenCompra buscarOrden(Long idOrden);

    /** Grilla "Detalle" de la orden, con "Recibido" vacío. */
    List<CantidadProductoDTO> filasRecibido(Long idOrden);

    void registrarIngreso(RegistrarIngresoDeProductoDTO dto, String usuario);

    void registrarMovimiento(RegistrarMovimientoDeAlmacenDTO dto, String usuario);
}
