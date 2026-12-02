package com.miaclub.controller;

import com.miaclub.model.dto.ActualizarEstadoDeEventoDTO;
import com.miaclub.model.dto.RegistrarEventoTematicoDTO;
import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.service.IEventoTematicoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CUS Registrar Evento Temático y Actualizar Estado de Evento. */
@Controller
@RequestMapping("/eventos")
public class EventoTematicoController {

    private final IEventoTematicoService eventoService;

    public EventoTematicoController(IEventoTematicoService eventoService) {
        this.eventoService = eventoService;
    }

    // ---------- Registrar Evento Temático ----------

    @GetMapping("/registrar")
    public String formulario(Model model) {
        model.addAttribute("evento", new RegistrarEventoTematicoDTO());
        return "eventos/evento-form";
    }

    @PostMapping("/registrar")
    public String registrar(@Valid @ModelAttribute("evento") RegistrarEventoTematicoDTO dto, BindingResult errores,
                            @SessionAttribute("usuario") Usuario usuario, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return "eventos/evento-form";                  // ¿Hay campos obligatorios vacíos? -> sí
        }
        EventoTematico evento = eventoService.registrarEvento(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Evento temático registrado correctamente");
        // ... y ejecutar CUS Registrar Envío de Información del Evento
        return "redirect:/eventos/envio?idEvento=" + evento.getIdEvento();
    }

    // ---------- Actualizar Estado de Evento ----------

    @GetMapping("/lista")
    public String lista(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("cambio", id == null ? new ActualizarEstadoDeEventoDTO() : eventoService.buscarParaActualizar(id));
        return vistaLista(model);
    }

    @PostMapping("/lista")
    public String actualizarEstado(@Valid @ModelAttribute("cambio") ActualizarEstadoDeEventoDTO dto, BindingResult errores,
                                   @SessionAttribute("usuario") Usuario usuario, Model model,
                                   RedirectAttributes redirect) {
        if (dto.getIdEvento() == null) {
            throw new ReglaNegocioException("Seleccione un evento");   // ¿Grilla "Eventos" sin selección? -> sí
        }
        if (errores.hasErrors()) {
            return vistaLista(model);                      // ¿Cuadro combinado "Nuevo estado" vacío? -> sí
        }
        eventoService.actualizarEstado(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Estado del evento actualizado correctamente");
        return "redirect:/eventos/lista";
    }

    private String vistaLista(Model model) {
        model.addAttribute("eventos", eventoService.listarEventos());   // grilla "Eventos"
        model.addAttribute("estados", EventoTematico.ESTADOS);
        return "eventos/lista";
    }
}
