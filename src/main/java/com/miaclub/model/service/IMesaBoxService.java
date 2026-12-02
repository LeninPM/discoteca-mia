package com.miaclub.model.service;

import com.miaclub.model.dto.ActualizarEstadoDeMesaDTO;
import com.miaclub.model.dto.ConsultarDisponibilidadDeBoxesYMesasDTO;
import com.miaclub.model.entity.MesaBox;

import java.util.List;
import java.util.Map;

public interface IMesaBoxService {

    /** Cuadro combinado "Evento": id -> texto. */
    Map<Long, String> listarEventos();

    /** Consultar Disponibilidad de Boxes y Mesas: grilla "Disponibles". */
    List<MesaBox> consultarDisponibilidad(ConsultarDisponibilidadDeBoxesYMesasDTO dto);

    /** Actualizar Estado de Mesa: grilla "Mesas". */
    List<MesaBox> listarMesasBoxes();

    ActualizarEstadoDeMesaDTO buscarParaActualizar(Long idMesaBox);

    void actualizarEstado(ActualizarEstadoDeMesaDTO dto, String usuario);
}
