package com.miaclub.model.service;

import com.miaclub.model.dto.RegistrarComprobanteDePagoDTO;
import com.miaclub.model.entity.ComprobantePago;

import java.util.Map;

public interface IComprobantePagoService {

    /** Cuadro combinado "Comanda": comandas liquidadas. */
    Map<Long, String> listarComandasLiquidadas();

    /** Devuelve el comprobante para mostrarlo con el botón "Imprimir". */
    ComprobantePago registrarComprobante(RegistrarComprobanteDePagoDTO dto, String usuario);
}
