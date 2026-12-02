package com.miaclub.model.service;

import com.miaclub.model.dto.ActualizarLiquidacionDTO;
import com.miaclub.model.dto.RegistrarComisionesDTO;
import com.miaclub.model.dto.RegistrarLiquidacionDTO;
import com.miaclub.model.dto.RegistrarPagoDeComisionDTO;
import com.miaclub.model.entity.LiquidacionComision;

import java.util.List;
import java.util.Map;

/** CUS Registrar Comisiones, Registrar Liquidación, Actualizar Liquidación y Registrar Pago de Comisión. */
public interface IComisionService {

    Map<Long, String> listarEventos();

    Map<Long, String> listarPromotores();

    List<String> listarMetodosPago();

    /** Grilla "Liquidaciones": pendientes y pagadas. */
    List<LiquidacionComision> listarLiquidaciones();

    LiquidacionComision registrarComision(RegistrarComisionesDTO dto, String usuario);

    void registrarLiquidacion(RegistrarLiquidacionDTO dto, String usuario);

    ActualizarLiquidacionDTO buscarParaActualizar(Long idLiquidacion);

    void actualizarLiquidacion(ActualizarLiquidacionDTO dto, String usuario);

    void registrarPago(RegistrarPagoDeComisionDTO dto, String usuario);
}
