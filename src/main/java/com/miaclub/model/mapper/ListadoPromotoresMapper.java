package com.miaclub.model.mapper;

import com.miaclub.model.dto.RegistrarAsignacionDePromotoresDTO;
import com.miaclub.model.entity.ListadoPromotores;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class ListadoPromotoresMapper {

    /** Una asignación por cada promotor marcado en la lista de casillas. */
    public List<ListadoPromotores> aEntidades(RegistrarAsignacionDePromotoresDTO dto) {
        return dto.getIdPromotores().stream().map(idPromotor -> {
            ListadoPromotores asignacion = new ListadoPromotores();
            asignacion.setIdEvento(dto.getIdEvento());
            asignacion.setIdPromotor(idPromotor);
            asignacion.setIdCampana(dto.getIdCampana());
            asignacion.setFechaAsignacion(LocalDate.now());
            return asignacion;
        }).toList();
    }
}
