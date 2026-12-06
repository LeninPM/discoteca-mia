package com.miaclub.controller;

import com.miaclub.model.dto.ActualizarEstadoDeMesaDTO;
import com.miaclub.model.dto.ConsultarDisponibilidadDeBoxesYMesasDTO;
import com.miaclub.model.entity.MesaBox;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.IMesaBoxService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CUS Consultar Disponibilidad de Boxes y Mesas y Actualizar Estado de Mesa. */
@Controller
@RequestMapping("/reservas")
public class MesaBoxController {

    private final IMesaBoxService mesaBoxService;

    public MesaBoxController(IMesaBoxService mesaBoxService) {
        this.mesaBoxService = mesaBoxService;
    }

    // ---------- Consultar Disponibilidad de Boxes y Mesas ----------

    @GetMapping("/disponibilidad")
    public String disponibilidad(Model model, @RequestParam(required = false) String volver) {
        model.addAttribute("criterio", new ConsultarDisponibilidadDeBoxesYMesasDTO());
        model.addAttribute("volver", volver);           // "reserva" si lo invocó Registrar Reserva (<<include>>)
        return vistaDisponibilidad(model);
    }

    @PostMapping("/disponibilidad")
    public String buscar(@Valid @ModelAttribute("criterio") ConsultarDisponibilidadDeBoxesYMesasDTO dto,
                         BindingResult errores, Model model, @RequestParam(required = false) String volver) {
        model.addAttribute("volver", volver);
        if (!errores.hasErrors()) {                    // ¿Cuadro combinado "Evento" vacío? -> no
            model.addAttribute("disponibles", mesaBoxService.consultarDisponibilidad(dto));   // grilla "Disponibles"
        }
        return vistaDisponibilidad(model);
    }

    private String vistaDisponibilidad(Model model) {
        model.addAttribute("eventos", mesaBoxService.listarEventos());
        return "reservas/disponibilidad";
    }

    // ---------- Actualizar Estado de Mesa ----------

    @GetMapping("/estado-mesa")
    public String estadoMesa(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("cambio", id == null ? new ActualizarEstadoDeMesaDTO() : mesaBoxService.buscarParaActualizar(id));
        return vistaEstado(model);
    }

    @PostMapping("/estado-mesa")
    public String actualizarEstado(@Valid @ModelAttribute("cambio") ActualizarEstadoDeMesaDTO dto, BindingResult errores,
                                   @SessionAttribute("usuario") Usuario usuario, Model model,
                                   RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vistaEstado(model);                 // ¿Hay campos obligatorios vacíos? -> sí
        }
        mesaBoxService.actualizarEstado(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Estado actualizado correctamente");
        return "redirect:/reservas/estado-mesa";
    }

    private String vistaEstado(Model model) {
        model.addAttribute("mesas", mesaBoxService.listarMesasBoxes());   // grilla "Mesas"
        model.addAttribute("estados", MesaBox.ESTADOS);
        return "reservas/estado-mesa";
    }
}
