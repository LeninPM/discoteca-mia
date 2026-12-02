package com.miaclub.model.service;

import com.miaclub.model.dto.RegistrarReservaDTO;

import java.util.Map;

public interface IReservaService {

    /** Cuadros combinados: id -> texto. */
    Map<Long, String> listarEventos();

    Map<Long, String> listarMesasBoxes();

    Map<Long, String> listarAbonosSinReserva();

    void registrarReserva(RegistrarReservaDTO dto, String usuario);
}
