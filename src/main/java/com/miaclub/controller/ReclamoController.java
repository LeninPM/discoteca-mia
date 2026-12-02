package com.miaclub.controller;

import com.miaclub.model.dto.RegistrarReclamoDTO;
import com.miaclub.model.entity.Reclamo;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.IReclamoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CUS Registrar Reclamo. */
@Controller
@RequestMapping("/abastecimiento/reclamo")
public class ReclamoController {

    private final IReclamoService reclamoService;

    public ReclamoController(IReclamoService reclamoService) {
        this.reclamoService = reclamoService;
    }

    @GetMapping
    public String formulario(@RequestParam(required = false) Long idOrden, Model model) {
        RegistrarReclamoDTO dto = new RegistrarReclamoDTO();
        dto.setIdOrden(idOrden);
        model.addAttribute("reclamo", dto);
        return vista(model);
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("reclamo") RegistrarReclamoDTO dto, BindingResult errores,
                            @SessionAttribute("usuario") Usuario usuario, Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vista(model);                           // ¿Hay campos obligatorios vacíos? -> sí
        }
        reclamoService.registrarReclamo(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Reclamo registrado correctamente");
        return "redirect:/abastecimiento/reclamo";
    }

    private String vista(Model model) {
        model.addAttribute("ingresos", reclamoService.listarIngresos());   // grilla "Ingresos"
        model.addAttribute("proveedores", reclamoService.listarProveedores());
        model.addAttribute("tipos", Reclamo.TIPOS);
        return "abastecimiento/reclamo";
    }
}
