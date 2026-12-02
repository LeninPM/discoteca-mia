package com.miaclub.model.mapper;

import com.miaclub.model.dto.ActualizarEstadoDeMesaDTO;
import com.miaclub.model.entity.MesaBox;
import org.springframework.stereotype.Component;

@Component
public class MesaBoxMapper {

    /** Llena el formulario "Actualizar estado de mesa" con el box o mesa elegido en la grilla. */
    public ActualizarEstadoDeMesaDTO aActualizarEstado(MesaBox mesa) {
        ActualizarEstadoDeMesaDTO dto = new ActualizarEstadoDeMesaDTO();
        dto.setIdMesaBox(mesa.getIdMesaBox());
        return dto;
    }
}
