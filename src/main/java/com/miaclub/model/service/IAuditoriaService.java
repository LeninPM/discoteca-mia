package com.miaclub.model.service;

import com.miaclub.model.dto.ConsultarLogDeAuditoriaDTO;
import com.miaclub.model.entity.LogAuditoria;

import java.util.List;

public interface IAuditoriaService {

    /** Cuadro combinado "Usuario". */
    List<String> listarUsuarios();

    List<LogAuditoria> consultarLog(ConsultarLogDeAuditoriaDTO dto);
}
