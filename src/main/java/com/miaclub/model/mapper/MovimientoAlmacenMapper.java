package com.miaclub.model.mapper;

import com.miaclub.model.dto.RegistrarMovimientoDeAlmacenDTO;
import com.miaclub.model.entity.MovimientoAlmacen;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class MovimientoAlmacenMapper {

    public MovimientoAlmacen aEntidad(RegistrarMovimientoDeAlmacenDTO dto) {
        return movimiento(dto.getIdProducto(), dto.getTipo(), dto.getCantidad(), dto.getMotivo().trim(), null);
    }

    /** Registrar Ingreso de Producto: una entrada por producto recibido de la orden. */
    public MovimientoAlmacen aEntradaDeOrden(Long idProducto, int cantidad, Long idOrden) {
        return movimiento(idProducto, MovimientoAlmacen.ENTRADA, cantidad, "Ingreso de la orden N.° " + idOrden, idOrden);
    }

    private MovimientoAlmacen movimiento(Long idProducto, String tipo, int cantidad, String motivo, Long idOrden) {
        MovimientoAlmacen m = new MovimientoAlmacen();
        m.setIdProducto(idProducto);
        m.setTipo(tipo);
        m.setCantidad(cantidad);
        m.setMotivo(motivo);
        m.setIdOrden(idOrden);
        m.setFecha(LocalDateTime.now());
        return m;
    }
}
