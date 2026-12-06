package com.miaclub.controller;

import com.miaclub.model.dto.ConsultarBoletoDeAccesoDTO;
import com.miaclub.model.dto.ConsultarListaDeInvitadosDTO;
import com.miaclub.model.dto.RegistrarIngresoDeAforoDTO;
import com.miaclub.model.entity.RegistroAcceso;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.IControlAccesoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CUS Consultar Boleto de Acceso, Consultar Lista de Invitados y Registrar Ingreso de Aforo (actor Seguridad). */
@Controller
@RequestMapping("/acceso")
public class ControlAccesoController {

    private final IControlAccesoService accesoService;

    public ControlAccesoController(IControlAccesoService accesoService) {
        this.accesoService = accesoService;
    }

    // ---------- Consultar Boleto de Acceso ----------

    @GetMapping("/boleto")
    public String boleto(Model model, @RequestParam(required = false) String volver) {
        model.addAttribute("criterio", new ConsultarBoletoDeAccesoDTO());
        model.addAttribute("volver", volver);           // "ingreso" si lo invocó Registrar Ingreso de Aforo (<<include>>)
        return vistaBoleto(model);
    }

    @PostMapping("/boleto")
    public String buscarBoleto(@Valid @ModelAttribute("criterio") ConsultarBoletoDeAccesoDTO dto, BindingResult errores,
                               Model model, @RequestParam(required = false) String volver) {
        model.addAttribute("volver", volver);
        if (!errores.hasErrors()) {                        // ¿Campo "Código" vacío? -> no
            model.addAttribute("boleto", accesoService.consultarBoleto(dto));   // datos y estado en etiquetas
        }
        return vistaBoleto(model);
    }

    private String vistaBoleto(Model model) {
        model.addAttribute("eventos", accesoService.listarEventos());
        return "acceso/boleto";
    }

    // ---------- Consultar Lista de Invitados ----------

    @GetMapping("/invitados")
    public String invitados(Model model) {
        model.addAttribute("criterios", new ConsultarListaDeInvitadosDTO());
        return vistaInvitados(model);
    }

    @PostMapping("/invitados")
    public String buscarInvitados(@Valid @ModelAttribute("criterios") ConsultarListaDeInvitadosDTO dto,
                                  BindingResult errores, Model model) {
        if (!errores.hasErrors()) {                        // ¿Hay campos obligatorios vacíos? -> no
            model.addAttribute("invitados", accesoService.consultarInvitados(dto));   // grilla "Invitados"
        }
        return vistaInvitados(model);
    }

    private String vistaInvitados(Model model) {
        model.addAttribute("eventos", accesoService.listarEventos());
        return "acceso/invitados";
    }

    // ---------- Registrar Ingreso de Aforo ----------

    @GetMapping("/ingreso")
    public String ingreso(Model model, @RequestParam(required = false) String boletoODni) {
        RegistrarIngresoDeAforoDTO dto = new RegistrarIngresoDeAforoDTO();
        dto.setBoletoODni(boletoODni);                  // código que devuelve Consultar Boleto de Acceso
        model.addAttribute("ingreso", dto);
        return "acceso/ingreso";
    }

    @PostMapping("/ingreso")
    public String registrarIngreso(@Valid @ModelAttribute("ingreso") RegistrarIngresoDeAforoDTO dto, BindingResult errores,
                                   @SessionAttribute("usuario") Usuario usuario, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return "acceso/ingreso";                       // ¿Campo "Boleto/DNI" vacío? -> sí
        }
        RegistroAcceso registro = accesoService.registrarIngreso(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Ingreso registrado correctamente");
        redirect.addFlashAttribute("ultimoIngreso", registro.getNombreCliente() + " (DNI " + registro.getDni()
                + ") - aforo actual: " + registro.getAforoActual());
        return "redirect:/acceso/ingreso";
    }
}
