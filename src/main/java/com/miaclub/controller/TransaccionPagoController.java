package com.miaclub.controller;

import com.miaclub.model.dto.RegistrarTransaccionDTO;
import com.miaclub.model.entity.TransaccionPago;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.ITransaccionPagoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CUS Registrar Transacción (actor Cajero; usa el Strategy de pagos). */
@Controller
@RequestMapping("/comanda/transaccion")
public class TransaccionPagoController {

    private final ITransaccionPagoService transaccionService;

    public TransaccionPagoController(ITransaccionPagoService transaccionService) {
        this.transaccionService = transaccionService;
    }

    /** idComanda y volver=liquidar llegan de Actualizar Comanda (su <<include>>). */
    @GetMapping
    public String formulario(@RequestParam(required = false) Long idComanda, @RequestParam(required = false) String volver,
                             Model model) {
        RegistrarTransaccionDTO dto = new RegistrarTransaccionDTO();
        dto.setIdComanda(idComanda);
        model.addAttribute("transaccion", dto);
        model.addAttribute("volver", volver);
        return vista(model);
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("transaccion") RegistrarTransaccionDTO dto, BindingResult errores,
                            @RequestParam(required = false) String volver,
                            @SessionAttribute("usuario") Usuario usuario, Model model, RedirectAttributes redirect) {
        model.addAttribute("volver", volver);
        if (errores.hasErrors()) {
            return vista(model);
        }
        TransaccionPago transaccion = transaccionService.registrarTransaccion(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Transacción registrada correctamente");
        java.math.BigDecimal vuelto = dto.getMonto().subtract(transaccion.getMonto());
        redirect.addFlashAttribute("detalle", "Comanda N.° " + transaccion.getIdComanda() + " - " + transaccion.getMedioPago()
                + " - cobrado S/ " + transaccion.getMonto()
                + (vuelto.signum() > 0 ? " - vuelto S/ " + vuelto : "")
                + (transaccion.getCodigoAutorizacion() == null ? "" : ", autorización " + transaccion.getCodigoAutorizacion()));
        if ("liquidar".equals(volver)) {               // sigue con el otro <<include>> de Actualizar Comanda
            return "redirect:/comanda/comprobante?volver=liquidar&idComanda=" + transaccion.getIdComanda();
        }
        return "redirect:/comanda/transaccion";
    }

    private String vista(Model model) {
        model.addAttribute("comandas", transaccionService.listarComandasPendientes());
        model.addAttribute("metodos", transaccionService.listarMetodosPago());
        return "comanda/transaccion";
    }
}
