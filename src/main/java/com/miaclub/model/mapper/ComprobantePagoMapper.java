package com.miaclub.model.mapper;

import com.miaclub.model.entity.ComandaPedido;
import com.miaclub.model.entity.ComprobantePago;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ComprobantePagoMapper {

    /** Llena (o vuelve a emitir) el comprobante de la comanda. documento puede ser null (boleta automática). */
    public void llenar(ComprobantePago comprobante, ComandaPedido comanda, String tipo, String documento) {
        comprobante.setIdComanda(comanda.getIdComanda());
        comprobante.setTipo(tipo);
        comprobante.setDocumento(documento);
        comprobante.setTotal(comanda.getTotal());
        comprobante.setFecha(LocalDateTime.now());
    }

    /** [verificar] Serie y número: B001 para boletas, F001 para facturas; el número es el id del comprobante. */
    public void asignarSerie(ComprobantePago comprobante) {
        String serie = "Factura".equals(comprobante.getTipo()) ? "F001" : "B001";
        comprobante.setSerieNumero(String.format("%s-%08d", serie, comprobante.getIdComprobante()));
    }
}
