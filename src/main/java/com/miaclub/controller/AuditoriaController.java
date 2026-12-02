package com.miaclub.controller;

import com.miaclub.model.dto.ConsultarLogDeAuditoriaDTO;
import com.miaclub.model.service.IAuditoriaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** CUS Consultar Log de Auditoría. */
@Controller
@RequestMapping("/auditoria/lista")
public class AuditoriaController {

    private final IAuditoriaService auditoriaService;

    public AuditoriaController(IAuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    public String formulario(Model model) {
        model.addAttribute("criterios", new ConsultarLogDeAuditoriaDTO());
        return vista(model);
    }

    @PostMapping
    public String buscar(@Valid @ModelAttribute("criterios") ConsultarLogDeAuditoriaDTO dto, BindingResult errores,
                         Model model) {
        if (!errores.hasErrors()) {                            // ¿"Fecha inicio" o "Fecha fin" vacías? -> no
            model.addAttribute("registros", auditoriaService.consultarLog(dto));   // grilla "Auditoría"
        }
        return vista(model);
    }

    private String vista(Model model) {
        model.addAttribute("usuarios", auditoriaService.listarUsuarios());
        return "auditoria/lista";
    }
}
