package com.miaclub.model.service;

import com.miaclub.model.dto.RegistrarAbonoDTO;
import com.miaclub.model.entity.ComprobanteAdelanto;
import com.miaclub.model.entity.Usuario;

import java.util.List;

public interface IAbonoService {

    List<String> listarMediosPago();

    /** Devuelve el abono registrado para "Generar constancia del abono". usuario: el de la sesión (dueño del abono y log). */
    ComprobanteAdelanto registrarAbono(RegistrarAbonoDTO dto, Usuario usuario);
}
