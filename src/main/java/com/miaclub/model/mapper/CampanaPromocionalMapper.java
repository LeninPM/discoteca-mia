package com.miaclub.model.mapper;

import com.miaclub.model.dto.ActualizarCampanaPromocionalDTO;
import com.miaclub.model.dto.RegistrarCampanaPromocionalDTO;
import com.miaclub.model.entity.CampanaPromocional;
import org.springframework.stereotype.Component;

@Component
public class CampanaPromocionalMapper {

    public CampanaPromocional aEntidad(RegistrarCampanaPromocionalDTO dto) {
        CampanaPromocional campana = new CampanaPromocional();
        campana.setNombre(dto.getNombre().trim());
        campana.setIdEvento(dto.getIdEvento());
        campana.setFechaInicio(dto.getFechaInicio());
        campana.setFechaFin(dto.getFechaFin());
        campana.setDescuento(dto.getDescuento());
        campana.setComisionPorPromotor(dto.getComisionPorPromotor());
        campana.setEstado("Activa");
        return campana;
    }

    public ActualizarCampanaPromocionalDTO aActualizar(CampanaPromocional campana) {
        ActualizarCampanaPromocionalDTO dto = new ActualizarCampanaPromocionalDTO();
        dto.setIdCampana(campana.getIdCampana());
        dto.setNombre(campana.getNombre());
        dto.setFechaInicio(campana.getFechaInicio());
        dto.setFechaFin(campana.getFechaFin());
        dto.setDescuento(campana.getDescuento());
        return dto;
    }

    public void actualizar(ActualizarCampanaPromocionalDTO dto, CampanaPromocional campana) {
        campana.setNombre(dto.getNombre().trim());
        campana.setFechaInicio(dto.getFechaInicio());
        campana.setFechaFin(dto.getFechaFin());
        campana.setDescuento(dto.getDescuento());
    }
}
