package com.miaclub.controller;

import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.MesaBox;
import com.miaclub.model.entity.CampanaPromocional;
import com.miaclub.model.repository.ICampanaPromocionalRepository;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IMesaBoxRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/** Portada pública e información visual; no administra eventos ni promociones. */
@Controller
public class PublicoController {

    private static final ZoneId ZONA_PERU = ZoneId.of("America/Lima");
    private final IEventoTematicoRepository eventos;
    private final IMesaBoxRepository mesas;
    private final ICampanaPromocionalRepository campanas;

    public PublicoController(IEventoTematicoRepository eventos, IMesaBoxRepository mesas,
                             ICampanaPromocionalRepository campanas) {
        this.eventos = eventos;
        this.mesas = mesas;
        this.campanas = campanas;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        LocalDate hoy = LocalDate.now(ZONA_PERU);
        List<EventoTematico> proximos = eventos.findAllByOrderByFechaAsc().stream()
                .filter(e -> e.getFecha() != null && !e.getFecha().isBefore(hoy))
                .filter(e -> "Publicado".equalsIgnoreCase(e.getEstado()))
                .limit(8)
                .toList();
        List<MesaBox> opciones = mesas.findAllByOrderByIdMesaBoxAsc().stream()
                .filter(m -> "Disponible".equalsIgnoreCase(m.getEstado()))
                .limit(8).toList();
        model.addAttribute("eventosPublicos", proximos);
        List<CampanaPromocional> promociones = campanas.findAllByOrderByFechaInicioDesc().stream()
                .filter(c -> "Activa".equalsIgnoreCase(c.getEstado()))
                .filter(c -> c.getFechaInicio() == null || !c.getFechaInicio().isAfter(hoy))
                .filter(c -> c.getFechaFin() != null && !c.getFechaFin().isBefore(hoy))
                .filter(c -> c.getDescuento() != null)
                .limit(8).toList();
        model.addAttribute("opcionesPublicas", opciones);
        model.addAttribute("promocionesPublicas", promociones);
        return "publico/inicio";
    }
}
