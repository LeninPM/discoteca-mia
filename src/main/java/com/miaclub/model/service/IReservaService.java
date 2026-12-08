package com.miaclub.model.service;

import com.miaclub.model.dto.RegistrarReservaDTO;
import com.miaclub.model.entity.Usuario;

import java.util.Map;

public interface IReservaService {

    /** Cuadros combinados: id -> texto. */
    Map<Long, String> listarEventos();

    Map<Long, String> listarMesasBoxes();

    void registrarReserva(RegistrarReservaDTO dto, Usuario usuario);
}
