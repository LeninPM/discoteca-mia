package com.miaclub.model.service;

import com.miaclub.model.dto.ActualizarPresupuestoDTO;
import com.miaclub.model.dto.RegistrarPresupuestoDTO;
import com.miaclub.model.entity.PresupuestoEvento;

import java.util.List;
import java.util.Map;

public interface IPresupuestoService {

    /** Cuadro combinado "Evento" y nombres para la grilla: id -> texto. */
    Map<Long, String> listarEventos();

    /** Grilla "Presupuestos". */
    List<PresupuestoEvento> listarPresupuestos();

    /** Devuelve el presupuesto registrado, para habilitar el botón "Actualizar presupuesto". */
    PresupuestoEvento registrarPresupuesto(RegistrarPresupuestoDTO dto, String usuario);

    ActualizarPresupuestoDTO buscarParaActualizar(Long idPresupuesto);

    void actualizarPresupuesto(ActualizarPresupuestoDTO dto, String usuario);
}
