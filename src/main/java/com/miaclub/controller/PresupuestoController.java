package com.miaclub.controller;

import com.miaclub.model.dto.ActualizarPresupuestoDTO;
import com.miaclub.model.dto.RegistrarPresupuestoDTO;
import com.miaclub.model.entity.PresupuestoEvento;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.IPresupuestoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CUS Registrar Presupuesto y Actualizar Presupuesto (misma plantilla). */
@Controller
@RequestMapping("/eventos/presupuesto")
public class PresupuestoController {

    private final IPresupuestoService presupuestoService;

    public PresupuestoController(IPresupuestoService presupuestoService) {
        this.presupuestoService = presupuestoService;
    }

    // ---------- Registrar Presupuesto ----------

    @GetMapping
    public String formulario(Model model) {
        model.addAttribute("registro", new RegistrarPresupuestoDTO());
        return vista(model);
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("registro") RegistrarPresupuestoDTO dto, BindingResult errores,
                            @SessionAttribute("usuario") Usuario usuario, Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vista(model);                           // ¿Hay campos obligatorios vacíos? -> sí
        }
        PresupuestoEvento presupuesto = presupuestoService.registrarPresupuesto(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Presupuesto registrado correctamente");
        redirect.addFlashAttribute("presupuestoRegistrado", presupuesto.getIdPresupuesto());   // Habilitar botón "Actualizar presupuesto"
        return "redirect:/eventos/presupuesto";
    }

    // ---------- Actualizar Presupuesto ----------

    @GetMapping("/actualizar")
    public String formularioActualizar(@RequestParam(required = false) Long id, Model model) {
        if (id == null) {
            return formulario(model);                      // sin selección: vuelve a la grilla "Presupuestos"
        }
        model.addAttribute("cambio", presupuestoService.buscarParaActualizar(id));
        return vista(model);
    }

    @PostMapping("/actualizar")
    public String actualizar(@Valid @ModelAttribute("cambio") ActualizarPresupuestoDTO dto, BindingResult errores,
                             @SessionAttribute("usuario") Usuario usuario, Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vista(model);                           // ¿Hay campos obligatorios vacíos? -> sí
        }
        presupuestoService.actualizarPresupuesto(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Presupuesto actualizado correctamente");
        return "redirect:/eventos/presupuesto/actualizar?id=" + dto.getIdPresupuesto();
    }

    private String vista(Model model) {
        model.addAttribute("eventos", presupuestoService.listarEventos());
        model.addAttribute("presupuestos", presupuestoService.listarPresupuestos());   // grilla "Presupuestos"
        return "eventos/presupuesto-form";
    }
}
