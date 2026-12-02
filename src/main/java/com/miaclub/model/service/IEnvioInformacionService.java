package com.miaclub.model.service;

import com.miaclub.model.dto.RegistrarEnvioDeInformacionDelEventoDTO;

import java.util.List;
import java.util.Map;

public interface IEnvioInformacionService {

    Map<Long, String> listarEventos();

    Map<Long, String> listarPromotores();

    /** Cuadro combinado "Medio de envío". */
    List<String> listarMediosEnvio();

    void registrarEnvio(RegistrarEnvioDeInformacionDelEventoDTO dto, String usuario);
}
