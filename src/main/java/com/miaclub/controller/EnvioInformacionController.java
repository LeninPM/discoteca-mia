package com.miaclub.controller;

import com.miaclub.model.dto.RegistrarEnvioDeInformacionDelEventoDTO;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.IEnvioInformacionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

/** CUS Registrar Envío de Información del Evento. */
@Controller
@RequestMapping("/eventos/envio")
public class EnvioInformacionController {

    private final IEnvioInformacionService envioService;

    public EnvioInformacionController(IEnvioInformacionService envioService) {
        this.envioService = envioService;
    }

    /** idEvento llega de Registrar Evento Temático, que ejecuta este CUS al terminar. */
    @GetMapping
    public String formulario(@RequestParam(required = false) Long idEvento, Model model) {
        RegistrarEnvioDeInformacionDelEventoDTO dto = new RegistrarEnvioDeInformacionDelEventoDTO();
        dto.setIdEvento(idEvento);
        model.addAttribute("envio", dto);
        return vista(model);
    }

    @PostMapping
    public String enviar(@Valid @ModelAttribute("envio") RegistrarEnvioDeInformacionDelEventoDTO dto, BindingResult errores,
                         @SessionAttribute("usuario") Usuario usuario, Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vista(model);                           // ¿Hay campos obligatorios vacíos? -> sí
        }
        envioService.registrarEnvio(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Información enviada correctamente");
        return "redirect:/eventos/envio";
    }

    private String vista(Model model) {
        Map<String, String> promotores = new LinkedHashMap<>();
        promotores.put(RegistrarEnvioDeInformacionDelEventoDTO.TODOS, "Todos los asignados al evento");
        envioService.listarPromotores().forEach((id, nombre) -> promotores.put(id.toString(), nombre));
        model.addAttribute("eventos", envioService.listarEventos());
        model.addAttribute("promotoresOpciones", promotores);
        model.addAttribute("medios", envioService.listarMediosEnvio());
        return "eventos/envio";
    }
}
