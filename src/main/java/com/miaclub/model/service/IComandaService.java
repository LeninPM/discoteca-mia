package com.miaclub.model.service;

import com.miaclub.model.dto.ActualizarComandaDTO;
import com.miaclub.model.dto.CantidadProductoDTO;
import com.miaclub.model.dto.RegistrarComandaDTO;
import com.miaclub.model.entity.ComandaPedido;
import com.miaclub.model.entity.ListadoProducto;

import java.util.List;
import java.util.Map;

/** CUS Registrar Comanda y Actualizar Comanda. */
public interface IComandaService {

    /** Cuadro combinado "Mesa/Box": id -> texto. */
    Map<Long, String> listarMesasBoxes();

    /** Grilla "Catálogo" de Registrar Comanda (productos con stock) y nombres para el pedido. */
    List<ListadoProducto> listarCatalogo();

    Map<Long, ListadoProducto> productosPorId();

    /** Botón "Agregar al pedido": suma la línea al pedido en curso. */
    void agregarAlPedido(RegistrarComandaDTO dto, List<CantidadProductoDTO> pedido);

    /** Botón "Registrar". */
    ComandaPedido registrarComanda(Long idMesaBox, List<CantidadProductoDTO> pedido, String usuario);

    /** Grilla "Comandas". */
    List<ComandaPedido> listarComandas();

    List<String> listarMetodosPago();

    void actualizarComanda(ActualizarComandaDTO dto, String usuario);
}
