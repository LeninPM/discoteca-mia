package com.miaclub.model.service;

import com.miaclub.model.dto.RegistrarPadronDeInvitadosDTO;

import java.util.Map;

public interface IPadronService {

    Map<Long, String> listarEventos();

    /** idUsuario: usuario de la sesión, que debe ser un promotor. */
    void registrarInvitado(RegistrarPadronDeInvitadosDTO dto, Long idUsuario, String usuario);
}
