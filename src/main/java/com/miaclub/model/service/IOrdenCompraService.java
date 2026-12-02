package com.miaclub.model.service;

import com.miaclub.model.dto.ActualizarOrdenDeCompraDTO;
import com.miaclub.model.dto.CantidadProductoDTO;
import com.miaclub.model.dto.ConsultarOrdenDeCompraDTO;
import com.miaclub.model.dto.RegistrarOrdenDeCompraDTO;
import com.miaclub.model.entity.ListadoProducto;
import com.miaclub.model.entity.OrdenCompra;

import java.util.List;
import java.util.Map;

/** CUS Registrar Orden de Compra, Actualizar Orden de Compra y Consultar Orden de Compra. */
public interface IOrdenCompraService {

    /** Cuadro combinado "Proveedor" y nombres en las grillas: id -> razón social. */
    Map<Long, String> listarProveedores();

    /** Productos por id, para mostrar nombre y stock en las grillas. */
    Map<Long, ListadoProducto> productosPorId();

    /** Grilla "Detalle de compra" vacía: una fila por producto. */
    List<CantidadProductoDTO> filasDetalle();

    void registrarOrden(RegistrarOrdenDeCompraDTO dto, String usuario);

    /** Grilla "Órdenes pendientes" (muestra todas; solo las pendientes se pueden atender). */
    List<OrdenCompra> listarOrdenes();

    void actualizarOrden(ActualizarOrdenDeCompraDTO dto, String usuario);

    /** Grilla "Órdenes de compra". */
    List<OrdenCompra> consultarOrdenes(ConsultarOrdenDeCompraDTO dto);
}
