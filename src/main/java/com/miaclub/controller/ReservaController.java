package com.miaclub.controller;

import com.miaclub.model.dto.ConsultarDisponibilidadDeBoxesYMesasDTO;
import com.miaclub.model.dto.RegistrarReservaDTO;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.service.IAbonoService;
import com.miaclub.model.service.IMesaBoxService;
import com.miaclub.model.service.IReservaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * CUS Registrar Reserva. Sus tres <<include>> están en el mismo formulario:
 * Consultar Disponibilidad de Boxes y Mesas (grilla al elegir el evento), Registrar Abono (monto y medio de pago)
 * y Actualizar Estado de Mesa (el servicio deja el box o mesa en "Reservada").
 */
@Controller
@RequestMapping("/reservas/registrar")
public class ReservaController {

    private final IReservaService reservaService;
    private final IMesaBoxService mesaBoxService;
    private final IAbonoService abonoService;

    public ReservaController(IReservaService reservaService, IMesaBoxService mesaBoxService, IAbonoService abonoService) {
        this.reservaService = reservaService;
        this.mesaBoxService = mesaBoxService;
        this.abonoService = abonoService;
    }

    @GetMapping
    public String formulario(@SessionAttribute("usuario") Usuario usuario, Model model) {
        RegistrarReservaDTO dto = new RegistrarReservaDTO();
        if (Usuario.CLIENTE.equals(usuario.getRol())) {   // el cliente reserva para sí mismo: sus datos ya están en su cuenta
            dto.setNombreCliente(usuario.getNombres());
            dto.setDniCliente(usuario.getDni());
        }
        model.addAttribute("reserva", dto);
        return vista(dto, model);                               // Mostrar formulario "Registrar reserva"
    }

    /** Botón "Consultar disponibilidad": vuelve al mismo formulario con la grilla de boxes y mesas libres. */
    @PostMapping("/disponibilidad")
    public String consultarDisponibilidad(@ModelAttribute("reserva") RegistrarReservaDTO dto, Model model) {
        if (dto.getIdEvento() == null) {
            model.addAttribute("error", "Seleccione un evento");
        }
        return vista(dto, model);
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("reserva") RegistrarReservaDTO dto, BindingResult errores,
                            @SessionAttribute("usuario") Usuario usuario, Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vista(dto, model);                  // ¿Hay campos obligatorios vacíos? -> sí
        }
        reservaService.registrarReserva(dto, usuario);
        redirect.addFlashAttribute("ok", "Reserva registrada correctamente");
        return "redirect:/reservas/registrar";
    }

    private String vista(RegistrarReservaDTO dto, Model model) {
        model.addAttribute("eventos", reservaService.listarEventos());
        model.addAttribute("mediosPago", abonoService.listarMediosPago());
        if (dto.getIdEvento() != null) {               // <<include>> Consultar Disponibilidad de Boxes y Mesas
            ConsultarDisponibilidadDeBoxesYMesasDTO criterio = new ConsultarDisponibilidadDeBoxesYMesasDTO();
            criterio.setIdEvento(dto.getIdEvento());
            try {
                model.addAttribute("disponibles", mesaBoxService.consultarDisponibilidad(criterio));
            } catch (ReglaNegocioException e) {
                model.addAttribute("error", e.getMessage());   // "No hay disponibilidad para el evento"
            }
        }
        return "reservas/formulario";
    }
}
