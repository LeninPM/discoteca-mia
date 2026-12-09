package com.miaclub.controller;

import com.miaclub.model.dto.ActualizarLiquidacionDTO;
import com.miaclub.model.dto.RegistrarComisionesDTO;
import com.miaclub.model.dto.RegistrarLiquidacionDTO;
import com.miaclub.model.dto.RegistrarPagoDeComisionDTO;
import com.miaclub.model.entity.LiquidacionComision;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.IComisionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CUS Registrar Comisiones, Registrar Liquidación, Actualizar Liquidación y Registrar Pago de Comisión. */
@Controller
@RequestMapping("/campanas")
public class ComisionController {

    private final IComisionService comisionService;

    public ComisionController(IComisionService comisionService) {
        this.comisionService = comisionService;
    }

    // ---------- Registrar Comisiones ----------

    /** idEvento/idPromotor llegan de Consultar Registro de Acceso (su <<include>>); volver=liquidacion si lo invocó Registrar Liquidación. */
    @GetMapping("/comisiones")
    public String comisiones(@RequestParam(required = false) Long idEvento, @RequestParam(required = false) Long idPromotor,
                             @RequestParam(required = false) String volver, Model model) {
        RegistrarComisionesDTO dto = new RegistrarComisionesDTO();
        dto.setIdEvento(idEvento);
        dto.setIdPromotor(idPromotor);
        model.addAttribute("comision", dto);
        model.addAttribute("volver", volver);
        return vistaCombos(model, "campanas/comisiones");
    }

    @PostMapping("/comisiones")
    public String registrarComision(@Valid @ModelAttribute("comision") RegistrarComisionesDTO dto, BindingResult errores,
                                    @RequestParam(required = false) String volver,
                                    @SessionAttribute("usuario") Usuario usuario, Model model, RedirectAttributes redirect) {
        model.addAttribute("volver", volver);
        if (errores.hasErrors()) {
            return vistaCombos(model, "campanas/comisiones");
        }
        LiquidacionComision comision = comisionService.registrarComision(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Comisión registrada correctamente");
        redirect.addFlashAttribute("calculo", comision.getCantidadIngresos() + " ingresos - comisión S/ "
                + comision.getMontoComision());
        if ("liquidacion".equals(volver)) {             // devuelve evento y promotor a Registrar Liquidación
            redirect.addFlashAttribute("comisionRegistrada", dto);
            return "redirect:/campanas/comisiones?volver=liquidacion";
        }
        return "redirect:/campanas/comisiones";
    }

    // ---------- Registrar y Actualizar Liquidación (misma plantilla) ----------

    /** idEvento/idPromotor llegan de Registrar Comisiones (su <<include>>). */
    @GetMapping("/liquidacion")
    public String liquidacion(@RequestParam(required = false) Long idEvento, @RequestParam(required = false) Long idPromotor,
                              Model model) {
        RegistrarLiquidacionDTO dto = new RegistrarLiquidacionDTO();
        dto.setIdEvento(idEvento);
        dto.setIdPromotor(idPromotor);
        model.addAttribute("registro", dto);
        return vistaLiquidacion(model);
    }

    @PostMapping("/liquidacion")
    public String registrarLiquidacion(@Valid @ModelAttribute("registro") RegistrarLiquidacionDTO dto, BindingResult errores,
                                       @SessionAttribute("usuario") Usuario usuario, Model model,
                                       RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vistaLiquidacion(model);
        }
        comisionService.registrarLiquidacion(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Liquidación registrada correctamente");
        return "redirect:/campanas/liquidacion";
    }

    @GetMapping("/liquidacion/actualizar")
    public String liquidacionActualizar(@RequestParam(required = false) Long id, Model model) {
        if (id == null) {
            return liquidacion(null, null, model);
        }
        model.addAttribute("cambio", comisionService.buscarParaActualizar(id));
        return vistaLiquidacion(model);
    }

    @PostMapping("/liquidacion/actualizar")
    public String actualizarLiquidacion(@Valid @ModelAttribute("cambio") ActualizarLiquidacionDTO dto, BindingResult errores,
                                        @SessionAttribute("usuario") Usuario usuario, Model model,
                                        RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vistaLiquidacion(model);
        }
        comisionService.actualizarLiquidacion(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Liquidación actualizada correctamente");
        return "redirect:/campanas/liquidacion/actualizar?id=" + dto.getIdLiquidacion();
    }

    // ---------- Registrar Pago de Comisión ----------

    @GetMapping("/pago-comision")
    public String pago(@RequestParam(required = false) Long id, Model model) {
        RegistrarPagoDeComisionDTO dto = new RegistrarPagoDeComisionDTO();
        dto.setIdLiquidacion(id);
        model.addAttribute("pago", dto);
        return vistaPago(model);
    }

    @PostMapping("/pago-comision")
    public String registrarPago(@Valid @ModelAttribute("pago") RegistrarPagoDeComisionDTO dto, BindingResult errores,
                                @SessionAttribute("usuario") Usuario usuario, Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vistaPago(model);                       // ¿Hay campos obligatorios vacíos? -> sí
        }
        comisionService.registrarPago(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Pago registrado correctamente");
        return "redirect:/campanas/pago-comision";
    }

    // ---------- Datos de las pantallas ----------

    private String vistaCombos(Model model, String plantilla) {
        model.addAttribute("eventos", comisionService.listarEventos());
        model.addAttribute("promotores", comisionService.listarPromotores());
        return plantilla;
    }

    private String vistaLiquidacion(Model model) {
        model.addAttribute("liquidaciones", comisionService.listarLiquidaciones());   // grilla "Liquidaciones"
        return vistaCombos(model, "campanas/liquidacion-form");
    }

    private String vistaPago(Model model) {
        model.addAttribute("liquidaciones", comisionService.listarLiquidaciones());
        model.addAttribute("metodos", comisionService.listarMetodosPago());
        return vistaCombos(model, "campanas/pago-comision");
    }
}
