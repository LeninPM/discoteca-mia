package com.miaclub.controller;

import com.miaclub.model.dto.RegistrarAbonoDTO;
import com.miaclub.model.entity.ComprobanteAdelanto;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.IAbonoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CUS Registrar Abono. */
@Controller
@RequestMapping("/reservas/abono")
public class AbonoController {

    private final IAbonoService abonoService;

    public AbonoController(IAbonoService abonoService) {
        this.abonoService = abonoService;
    }

    @GetMapping
    public String formulario(Model model, @RequestParam(required = false) String volver) {
        model.addAttribute("abono", new RegistrarAbonoDTO());
        model.addAttribute("volver", volver);           // "reserva" si lo invocó Registrar Reserva (<<include>>)
        return vista(model);                           // Mostrar formulario "Registrar abono"
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("abono") RegistrarAbonoDTO dto, BindingResult errores,
                            @SessionAttribute("usuario") Usuario usuario,
                            Model model, RedirectAttributes redirect,
                            @RequestParam(required = false) String volver) {
        model.addAttribute("volver", volver);
        if (errores.hasErrors()) {
            return vista(model);                       // ¿Hay campos obligatorios vacíos? -> sí
        }
        ComprobanteAdelanto abono = abonoService.registrarAbono(dto, usuario);
        redirect.addFlashAttribute("ok", "Abono registrado correctamente");
        redirect.addFlashAttribute("constancia", abono);   // Generar constancia del abono
        if ("reserva".equals(volver)) {                   // vuelve a Registrar Reserva con el abono ya elegido
            return "redirect:/reservas/registrar?idComprobante=" + abono.getIdComprobante();
        }
        return "redirect:/reservas/abono";
    }

    private String vista(Model model) {
        model.addAttribute("mediosPago", abonoService.listarMediosPago());
        return "reservas/abono";
    }
}
