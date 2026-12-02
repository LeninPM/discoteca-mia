package com.miaclub.model.service;

import com.miaclub.model.dto.RegistrarReclamoDTO;
import com.miaclub.model.entity.OrdenCompra;

import java.util.List;
import java.util.Map;

public interface IReclamoService {

    /** Grilla "Ingresos": órdenes autorizadas o recibidas. */
    List<OrdenCompra> listarIngresos();

    Map<Long, String> listarProveedores();

    void registrarReclamo(RegistrarReclamoDTO dto, String usuario);
}
