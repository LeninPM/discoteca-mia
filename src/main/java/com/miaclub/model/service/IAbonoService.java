package com.miaclub.model.service;

import com.miaclub.model.dto.RegistrarAbonoDTO;
import com.miaclub.model.entity.ComprobanteAdelanto;

import java.util.List;

public interface IAbonoService {

    List<String> listarMediosPago();

    /** Devuelve el abono registrado para "Generar constancia del abono". usuario: correo de la sesión, para el log. */
    ComprobanteAdelanto registrarAbono(RegistrarAbonoDTO dto, String usuario);
}
