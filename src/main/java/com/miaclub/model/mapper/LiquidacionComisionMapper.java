package com.miaclub.model.mapper;

import com.miaclub.model.dto.ActualizarLiquidacionDTO;
import com.miaclub.model.dto.RegistrarPagoDeComisionDTO;
import com.miaclub.model.entity.LiquidacionComision;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class LiquidacionComisionMapper {

    /** Registrar Comisiones: comisión calculada que queda "Por liquidar". */
    public LiquidacionComision nuevaComision(Long idEvento, Long idPromotor) {
        LiquidacionComision comision = new LiquidacionComision();
        comision.setIdEvento(idEvento);
        comision.setIdPromotor(idPromotor);
        comision.setEstado(LiquidacionComision.POR_LIQUIDAR);
        return comision;
    }

    public void calcular(LiquidacionComision comision, long ingresos, BigDecimal comisionPorIngreso) {
        comision.setCantidadIngresos((int) ingresos);
        comision.setMontoComision(comisionPorIngreso.multiply(BigDecimal.valueOf(ingresos)));
        comision.setFechaCalculo(LocalDate.now());
    }

    public ActualizarLiquidacionDTO aActualizar(LiquidacionComision liquidacion) {
        ActualizarLiquidacionDTO dto = new ActualizarLiquidacionDTO();
        dto.setIdLiquidacion(liquidacion.getIdLiquidacion());
        dto.setCantidadIngresos(liquidacion.getCantidadIngresos());
        dto.setMontoComision(liquidacion.getMontoComision());
        return dto;
    }

    public void actualizar(ActualizarLiquidacionDTO dto, LiquidacionComision liquidacion) {
        liquidacion.setCantidadIngresos(dto.getCantidadIngresos());
        liquidacion.setMontoComision(dto.getMontoComision());
    }

    /** Registrar pago de comisión y actualizar estado de liquidación a "Pagada". */
    public void pagar(RegistrarPagoDeComisionDTO dto, LiquidacionComision liquidacion) {
        liquidacion.setMetodoPago(dto.getMetodoPago());
        liquidacion.setNumeroOperacion(dto.getNumeroOperacion().trim());
        liquidacion.setFechaPago(LocalDate.now());
        liquidacion.setEstado(LiquidacionComision.PAGADA);
    }
}
