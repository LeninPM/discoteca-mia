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

    /** idComanda y volver=liquidar llegan de Actualizar Comanda (su <<include>>). */
    @GetMapping
    public String formulario(@RequestParam(required = false) Long idComanda, @RequestParam(required = false) String volver,
                             Model model) {
        RegistrarComprobanteDePagoDTO dto = new RegistrarComprobanteDePagoDTO();
        dto.setIdComanda(idComanda);
        model.addAttribute("comprobanteForm", dto);
        model.addAttribute("volver", volver);
        model.addAttribute("comandas", comprobanteService.listarComandasLiquidadas());
        model.addAttribute("tipos", ComprobantePago.TIPOS);
        return "comanda/comprobante";
    }

    @PostMapping
    public String registrar(@ModelAttribute("comprobanteForm") RegistrarComprobanteDePagoDTO dto,
                            @RequestParam(required = false) String volver,
                            @SessionAttribute("usuario") Usuario usuario, RedirectAttributes redirect) {
        ComprobantePago comprobante = comprobanteService.registrarComprobante(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Comprobante registrado correctamente");   // [verificar] el DAS no tiene mensaje final
        redirect.addFlashAttribute("comprobante", comprobante);                     // se muestra con el botón "Imprimir"
        return "liquidar".equals(volver) ? "redirect:/comanda/comprobante?volver=liquidar" : "redirect:/comanda/comprobante";
    }
}
