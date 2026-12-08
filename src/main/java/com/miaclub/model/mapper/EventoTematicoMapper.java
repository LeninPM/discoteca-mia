package com.miaclub.model.mapper;

import com.miaclub.model.entity.EventoTematico;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class EventoTematicoMapper {

    /** Opciones del cuadro combinado "Evento": id -> texto. */
    public Map<Long, String> aOpciones(List<EventoTematico> eventos) {
        Map<Long, String> opciones = new LinkedHashMap<>();
        eventos.forEach(e -> opciones.put(e.getIdEvento(), e.getDescripcion()));
        return opciones;
    }
}
