package com.miaclub.model.service;

import com.miaclub.model.dto.ActualizarCampanaPromocionalDTO;
import com.miaclub.model.dto.RegistrarCampanaPromocionalDTO;
import com.miaclub.model.entity.CampanaPromocional;

import java.util.List;
import java.util.Map;

public interface ICampanaService {

    Map<Long, String> listarEventos();

    /** Grilla "Campañas". */
    List<CampanaPromocional> listarCampanas();

    void registrarCampana(RegistrarCampanaPromocionalDTO dto, String usuario);

    ActualizarCampanaPromocionalDTO buscarParaActualizar(Long idCampana);

    void actualizarCampana(ActualizarCampanaPromocionalDTO dto, String usuario);
}
