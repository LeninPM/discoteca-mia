package com.miaclub.model.service;

import com.miaclub.model.dto.ConsultarRegistroDeAccesoDTO;
import com.miaclub.model.entity.RegistroAcceso;

import java.util.List;
import java.util.Map;

public interface IRegistroAccesoService {

    Map<Long, String> listarEventos();

    Map<Long, String> listarPromotores();

    /** Grilla "Ingresos". */
    List<RegistroAcceso> consultarIngresos(ConsultarRegistroDeAccesoDTO dto);
}
