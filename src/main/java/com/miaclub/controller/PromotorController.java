package com.miaclub.controller;

import java.util.List;
import java.util.ArrayList;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.dto.ConsultarListaDePromotoresDTO;
import com.miaclub.model.dto.RegistrarAsignacionDePromotoresDTO;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.IPromotorService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CUS Consultar Lista de Promotores y Registrar Asignación de Promotores. */
@Controller
@RequestMapping("/eventos")
public class PromotorController {

    private final IPromotorService promotorService;

    public PromotorController(IPromotorService promotorService) {
        this.promotorService = promotorService;
    }

    // ---------- Consultar Lista de Promotores ----------

    /** volver=asignacion si lo invocó Registrar Asignación de Promotores (<<include>>). */
    @GetMapping("/promotores")
    public String lista(@RequestParam(required = false) String volver, Model model) {
        model.addAttribute("criterios", new ConsultarListaDePromotoresDTO());
        model.addAttribute("volver", volver);
        return vistaLista(model);
    }

    @PostMapping("/promotores")
    public String buscar(@Valid @ModelAttribute("criterios") ConsultarListaDePromotoresDTO dto, BindingResult errores,
                         @RequestParam(required = false) String volver, Model model) {
        model.addAttribute("volver", volver);
        if (!errores.hasErrors()) {                        // ¿Cuadro combinado "Evento" vacío? -> no
            model.addAttribute("promotores", promotorService.consultarLista(dto));   // grilla "Promotores"
        }
        return vistaLista(model);
    }

    private String vistaLista(Model model) {
        model.addAttribute("eventos", promotorService.listarEventos());
        return "eventos/promotores";
    }

    // ---------- Registrar Asignación de Promotores ----------

    /** idEvento llega de Consultar Lista de Promotores (su <<include>>) con los promotores que ya tiene asignados. */
    @GetMapping("/asignacion")
    public String asignacion(@RequestParam(required = false) Long idEvento, Model model) {
        RegistrarAsignacionDePromotoresDTO dto = new RegistrarAsignacionDePromotoresDTO();
        dto.setIdEvento(idEvento);
        model.addAttribute("asignacion", dto);
        if (idEvento != null) {
            ConsultarListaDePromotoresDTO criterios = new ConsultarListaDePromotoresDTO();
            criterios.setIdEvento(idEvento);
            List<Long> yaAsignados = new ArrayList<>();
            try {
                promotorService.consultarLista(criterios).forEach(p -> yaAsignados.add(p.getIdPromotor()));
            } catch (ReglaNegocioException sinPromotores) {
                // el evento aún no tiene promotores asignados
            }
            model.addAttribute("yaAsignados", yaAsignados);
        }
        return vistaAsignacion(model);
    }

    @PostMapping("/asignacion")
    public String asignar(@Valid @ModelAttribute("asignacion") RegistrarAsignacionDePromotoresDTO dto,
                          BindingResult errores, @SessionAttribute("usuario") Usuario usuario, Model model,
                          RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vistaAsignacion(model);                 // ¿Hay campos obligatorios vacíos? -> sí
        }
        promotorService.registrarAsignacion(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Promotor asignado correctamente");
        return "redirect:/eventos/asignacion";
    }

    private String vistaAsignacion(Model model) {
        model.addAttribute("eventos", promotorService.listarEventos());
        model.addAttribute("promotoresOpciones", promotorService.listarPromotores());
        model.addAttribute("campanas", promotorService.listarCampanas());
        return "eventos/asignacion";
    }
}
