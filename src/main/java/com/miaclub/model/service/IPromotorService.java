package com.miaclub.model.service;

import com.miaclub.model.dto.ConsultarListaDePromotoresDTO;
import com.miaclub.model.dto.RegistrarAsignacionDePromotoresDTO;
import com.miaclub.model.entity.Promotor;

import java.util.List;
import java.util.Map;

public interface IPromotorService {

    /** Cuadros combinados y lista de casillas: id -> texto. */
    Map<Long, String> listarEventos();

    Map<Long, String> listarPromotores();

    Map<Long, String> listarCampanas();

    /** Consultar Lista de Promotores: grilla "Promotores". */
    List<Promotor> consultarLista(ConsultarListaDePromotoresDTO dto);

    void registrarAsignacion(RegistrarAsignacionDePromotoresDTO dto, String usuario);
}
