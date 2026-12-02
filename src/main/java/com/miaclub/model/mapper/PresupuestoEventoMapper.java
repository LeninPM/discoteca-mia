package com.miaclub.model.mapper;

import com.miaclub.model.dto.ActualizarPresupuestoDTO;
import com.miaclub.model.dto.ConceptoPresupuestoDTO;
import com.miaclub.model.dto.RegistrarPresupuestoDTO;
import com.miaclub.model.entity.PresupuestoEvento;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/** Convierte la grilla "Conceptos" en el texto del campo detalle ("concepto: monto" por línea) y al revés. */
@Component
public class PresupuestoEventoMapper {

    public PresupuestoEvento aEntidad(RegistrarPresupuestoDTO dto) {
        PresupuestoEvento presupuesto = new PresupuestoEvento();
        presupuesto.setIdEvento(dto.getIdEvento());
        presupuesto.setMontoTotal(dto.getMontoTotal());
        presupuesto.setDetalle(aDetalle(dto.getConceptos()));
        presupuesto.setEstado("Pendiente");
        return presupuesto;
    }

    public void actualizar(ActualizarPresupuestoDTO dto, PresupuestoEvento presupuesto) {
        presupuesto.setMontoTotal(dto.getMontoTotal());
        presupuesto.setDetalle(aDetalle(dto.getConceptos()));
    }

    /** Llena el formulario de Actualizar Presupuesto con los datos guardados. */
    public ActualizarPresupuestoDTO aActualizar(PresupuestoEvento presupuesto) {
        ActualizarPresupuestoDTO dto = new ActualizarPresupuestoDTO();
        dto.setIdPresupuesto(presupuesto.getIdPresupuesto());
        dto.setMontoTotal(presupuesto.getMontoTotal());
        List<ConceptoPresupuestoDTO> filas = RegistrarPresupuestoDTO.filasVacias();
        String[] lineas = presupuesto.getDetalle() == null ? new String[0] : presupuesto.getDetalle().split("\n");
        for (int i = 0; i < lineas.length && i < filas.size(); i++) {
            int separador = lineas[i].lastIndexOf(": ");
            filas.set(i, new ConceptoPresupuestoDTO(lineas[i].substring(0, separador),
                    new BigDecimal(lineas[i].substring(separador + 2))));
        }
        dto.setConceptos(filas);
        return dto;
    }

    private String aDetalle(List<ConceptoPresupuestoDTO> conceptos) {
        return conceptos.stream().filter(ConceptoPresupuestoDTO::estaCompleta)
                .map(c -> c.getConcepto().trim() + ": " + c.getMonto().toPlainString())
                .collect(Collectors.joining("\n"));
    }
}
