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
    public String formulario(@SessionAttribute("usuario") Usuario usuario, Model model,
                             @RequestParam(required = false) Long idEvento,
                             @RequestParam(required = false) Long idMesaBox,
                             @RequestParam(required = false) Long idComprobante) {
        RegistrarReservaDTO dto = new RegistrarReservaDTO();
        // Datos que devuelven los CUS incluidos: Consultar Disponibilidad (evento y box/mesa) y Registrar Abono
        dto.setIdEvento(idEvento);
        dto.setIdMesaBox(idMesaBox);
        dto.setIdComprobante(idComprobante);
        if (Usuario.CLIENTE.equals(usuario.getRol())) {   // el cliente reserva para sí mismo: sus datos ya están en su cuenta
            dto.setNombreCliente(usuario.getNombres());
            dto.setDniCliente(usuario.getDni());
        }
        model.addAttribute("reserva", dto);
        return vista(usuario, model);                           // Mostrar formulario "Registrar reserva"
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("reserva") RegistrarReservaDTO dto, BindingResult errores,
                            @SessionAttribute("usuario") Usuario usuario, Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vista(usuario, model);              // ¿Hay campos obligatorios vacíos? -> sí
        }
        reservaService.registrarReserva(dto, usuario);
        redirect.addFlashAttribute("ok", "Reserva registrada correctamente");
        return "redirect:/reservas/registrar";
    }

    private String vista(Usuario usuario, Model model) {
        model.addAttribute("eventos", reservaService.listarEventos());
        model.addAttribute("mesas", reservaService.listarMesasBoxes());
        model.addAttribute("abonos", reservaService.listarAbonosSinReserva(usuario));
        return "reservas/formulario";
    }
}
