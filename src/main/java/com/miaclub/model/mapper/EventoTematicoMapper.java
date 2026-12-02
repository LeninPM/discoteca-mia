package com.miaclub.model.mapper;

import com.miaclub.model.dto.RegistrarEventoTematicoDTO;
import com.miaclub.model.entity.EventoTematico;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class EventoTematicoMapper {

    public EventoTematico aEntidad(RegistrarEventoTematicoDTO dto) {
        EventoTematico evento = new EventoTematico();
        evento.setNombre(dto.getNombre().trim());
        evento.setTematica(dto.getTematica().trim());
        evento.setFecha(dto.getFecha());
        evento.setPrecioEntrada(dto.getPrecioEntrada());
        evento.setEstado("Programado");
        return evento;
    }

    /** Opciones del cuadro combinado "Evento": id -> texto. */
    public Map<Long, String> aOpciones(List<EventoTematico> eventos) {
        Map<Long, String> opciones = new LinkedHashMap<>();
        eventos.forEach(e -> opciones.put(e.getIdEvento(), e.getDescripcion()));
        return opciones;
    }
}
