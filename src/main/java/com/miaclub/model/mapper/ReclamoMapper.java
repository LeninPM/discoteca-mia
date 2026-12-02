package com.miaclub.model.mapper;

import com.miaclub.model.dto.RegistrarReclamoDTO;
import com.miaclub.model.entity.Reclamo;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ReclamoMapper {

    public Reclamo aEntidad(RegistrarReclamoDTO dto) {
        Reclamo reclamo = new Reclamo();
        reclamo.setIdOrden(dto.getIdOrden());
        reclamo.setTipo(dto.getTipo());
        reclamo.setDescripcion(dto.getDescripcion().trim());
        reclamo.setEstado("Registrado");
        reclamo.setFecha(LocalDateTime.now());
        return reclamo;
    }
}
