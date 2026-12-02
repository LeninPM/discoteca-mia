package com.miaclub.controller;

import com.miaclub.model.dto.ConsultarRegistroDeAccesoDTO;
import com.miaclub.model.service.IRegistroAccesoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/** CUS Consultar Registro de Acceso. */
@Controller
@RequestMapping("/campanas/registro-acceso")
public class RegistroAccesoController {

    private final IRegistroAccesoService accesoService;

    public RegistroAccesoController(IRegistroAccesoService accesoService) {
        this.accesoService = accesoService;
    }

    @GetMapping
    public String formulario(Model model) {
        model.addAttribute("criterios", new ConsultarRegistroDeAccesoDTO());
        return vista(model);
    }

    @PostMapping
    public String buscar(@Valid @ModelAttribute("criterios") ConsultarRegistroDeAccesoDTO dto, BindingResult errores,
                         Model model) {
        if (!errores.hasErrors()) {                        // ¿Cuadro combinado "Evento" vacío? -> no
            model.addAttribute("ingresos", accesoService.consultarIngresos(dto));   // grilla "Ingresos"
        }
        return vista(model);
    }

    private String vista(Model model) {
        model.addAttribute("eventos", accesoService.listarEventos());
        model.addAttribute("promotores", accesoService.listarPromotores());
        return "campanas/registro-acceso";
    }
}
