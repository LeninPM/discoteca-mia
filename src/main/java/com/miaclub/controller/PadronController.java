package com.miaclub.controller;

import com.miaclub.model.dto.RegistrarPadronDeInvitadosDTO;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.IPadronService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CUS Registrar Padrón de Invitados (actor Promotor). */
@Controller
@RequestMapping("/campanas/padron")
public class PadronController {

    private final IPadronService padronService;

    public PadronController(IPadronService padronService) {
        this.padronService = padronService;
    }

    @GetMapping
    public String formulario(Model model) {
        model.addAttribute("invitado", new RegistrarPadronDeInvitadosDTO());
        return vista(model);
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("invitado") RegistrarPadronDeInvitadosDTO dto, BindingResult errores,
                            @SessionAttribute("usuario") Usuario usuario, Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vista(model);                           // ¿Hay campos obligatorios vacíos? -> sí
        }
        padronService.registrarInvitado(dto, usuario.getIdUsuario(), usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Invitado registrado correctamente");
        return "redirect:/campanas/padron";
    }

    private String vista(Model model) {
        model.addAttribute("eventos", padronService.listarEventos());
        return "campanas/padron";
    }
}
