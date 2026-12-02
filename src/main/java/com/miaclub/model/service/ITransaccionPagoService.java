package com.miaclub.model.service;

import com.miaclub.model.dto.RegistrarTransaccionDTO;
import com.miaclub.model.entity.TransaccionPago;

import java.util.List;
import java.util.Map;

public interface ITransaccionPagoService {

    /** Cuadro combinado "Comanda": comandas pendientes de pago. */
    Map<Long, String> listarComandasPendientes();

    List<String> listarMetodosPago();

    TransaccionPago registrarTransaccion(RegistrarTransaccionDTO dto, String usuario);
}
