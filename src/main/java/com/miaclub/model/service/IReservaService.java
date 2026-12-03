package com.miaclub.model.service;

import com.miaclub.model.dto.RegistrarReservaDTO;
import com.miaclub.model.entity.Usuario;

import java.util.Map;

public interface IReservaService {

    /** Cuadros combinados: id -> texto. */
    Map<Long, String> listarEventos();

    Map<Long, String> listarMesasBoxes();

    /** El cliente (rol Usuario) solo ve sus abonos; el Encargado de Reservas ve todos. */
    Map<Long, String> listarAbonosSinReserva(Usuario usuario);

    void registrarReserva(RegistrarReservaDTO dto, Usuario usuario);
}
