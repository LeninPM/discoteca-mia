package com.miaclub.controller;

import com.miaclub.model.dto.ActualizarCampanaPromocionalDTO;
import com.miaclub.model.dto.RegistrarCampanaPromocionalDTO;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.ICampanaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CUS Registrar Campaña Promocional y Actualizar Campaña Promocional (misma plantilla). */
@Controller
@RequestMapping("/campanas/formulario")
public class CampanaController {

    private final ICampanaService campanaService;

    public CampanaController(ICampanaService campanaService) {
        this.campanaService = campanaService;
    }

    @GetMapping
    public String formulario(Model model) {
        model.addAttribute("registro", new RegistrarCampanaPromocionalDTO());
        return vista(model);
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("registro") RegistrarCampanaPromocionalDTO dto, BindingResult errores,
                            @SessionAttribute("usuario") Usuario usuario, Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vista(model);                           // ¿Hay campos obligatorios vacíos? -> sí
        }
        campanaService.registrarCampana(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Campaña registrada correctamente");
        return "redirect:/campanas/formulario";
    }

    @GetMapping("/actualizar")
    public String formularioActualizar(@RequestParam(required = false) Long id, Model model) {
        if (id == null) {
            return formulario(model);                      // sin selección: vuelve a la grilla "Campañas"
        }
        model.addAttribute("cambio", campanaService.buscarParaActualizar(id));
        return vista(model);
    }

    @PostMapping("/actualizar")
    public String actualizar(@Valid @ModelAttribute("cambio") ActualizarCampanaPromocionalDTO dto, BindingResult errores,
                             @SessionAttribute("usuario") Usuario usuario, Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vista(model);
        }
        campanaService.actualizarCampana(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Campaña actualizada correctamente");
        return "redirect:/campanas/formulario/actualizar?id=" + dto.getIdCampana();
    }

    private String vista(Model model) {
        model.addAttribute("eventos", campanaService.listarEventos());
        model.addAttribute("campanas", campanaService.listarCampanas());   // grilla "Campañas"
        return "campanas/formulario";
    }
}
