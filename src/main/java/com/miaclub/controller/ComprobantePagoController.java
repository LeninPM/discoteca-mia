package com.miaclub.controller;

import com.miaclub.model.dto.RegistrarComprobanteDePagoDTO;
import com.miaclub.model.entity.ComprobantePago;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.IComprobantePagoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CUS Registrar Comprobante de Pago (actor Cajero). */
@Controller
@RequestMapping("/comanda/comprobante")
public class ComprobantePagoController {

    private final IComprobantePagoService comprobanteService;

    public ComprobantePagoController(IComprobantePagoService comprobanteService) {
        this.comprobanteService = comprobanteService;
    }

    @GetMapping
    public String formulario(Model model) {
        model.addAttribute("comprobanteForm", new RegistrarComprobanteDePagoDTO());
        model.addAttribute("comandas", comprobanteService.listarComandasLiquidadas());
        model.addAttribute("tipos", ComprobantePago.TIPOS);
        return "comanda/comprobante";
    }

    @PostMapping
    public String registrar(@ModelAttribute("comprobanteForm") RegistrarComprobanteDePagoDTO dto,
                            @SessionAttribute("usuario") Usuario usuario, RedirectAttributes redirect) {
        ComprobantePago comprobante = comprobanteService.registrarComprobante(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Comprobante registrado correctamente");   // [verificar] el DAS no tiene mensaje final
        redirect.addFlashAttribute("comprobante", comprobante);                     // se muestra con el botón "Imprimir"
        return "redirect:/comanda/comprobante";
    }
}
