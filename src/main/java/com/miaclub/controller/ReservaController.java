package com.miaclub.controller;

import com.miaclub.model.dto.RegistrarReservaDTO;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.IReservaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CUS Registrar Reserva. */
@Controller
@RequestMapping("/reservas/registrar")
public class ReservaController {

    private final IReservaService reservaService;

    public ReservaController(IReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping
    public String formulario(Model model) {
        model.addAttribute("reserva", new RegistrarReservaDTO());
        return vista(model);                           // Mostrar formulario "Registrar reserva"
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("reserva") RegistrarReservaDTO dto, BindingResult errores,
                            @SessionAttribute("usuario") Usuario usuario, Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vista(model);                       // ¿Hay campos obligatorios vacíos? -> sí
        }
        reservaService.registrarReserva(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Reserva registrada correctamente");
        return "redirect:/reservas/registrar";
    }

    private String vista(Model model) {
        model.addAttribute("eventos", reservaService.listarEventos());
        model.addAttribute("mesas", reservaService.listarMesasBoxes());
        model.addAttribute("abonos", reservaService.listarAbonosSinReserva());
        return "reservas/formulario";
    }
}
