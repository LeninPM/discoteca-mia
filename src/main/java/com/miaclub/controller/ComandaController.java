package com.miaclub.controller;

import com.miaclub.model.dto.ActualizarComandaDTO;
import com.miaclub.model.dto.CantidadProductoDTO;
import com.miaclub.model.dto.RegistrarComandaDTO;
import com.miaclub.model.entity.ComandaPedido;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.IComandaService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

/** CUS Registrar Comanda (Bartender) y Actualizar Comanda (Cajero). */
@Controller
@RequestMapping("/comanda")
public class ComandaController {

    /** El pedido en curso se guarda en la sesión hasta presionar "Registrar" (sin JavaScript). */
    private static final String PEDIDO = "pedido";
    private static final String PEDIDO_MESA = "pedidoMesa";

    private final IComandaService comandaService;

    public ComandaController(IComandaService comandaService) {
        this.comandaService = comandaService;
    }

    // ---------- Registrar Comanda ----------

    /** idProducto llega de Consultar Catálogo (su <<include>>). */
    @GetMapping({"/formulario", "/formulario/agregar"})
    public String formulario(@RequestParam(required = false) Long idProducto, Model model, HttpSession sesion) {
        RegistrarComandaDTO dto = new RegistrarComandaDTO();
        dto.setIdMesaBox((Long) sesion.getAttribute(PEDIDO_MESA));
        dto.setIdProducto(idProducto);
        model.addAttribute("linea", dto);
        return vistaFormulario(model, sesion);
    }

    /** Botón "Agregar al pedido". */
    @PostMapping("/formulario/agregar")
    public String agregar(@Valid @ModelAttribute("linea") RegistrarComandaDTO dto, BindingResult errores,
                          Model model, HttpSession sesion) {
        if (errores.hasErrors()) {
            return vistaFormulario(model, sesion);         // ¿Hay campos obligatorios vacíos? -> sí
        }
        List<CantidadProductoDTO> pedido = pedido(sesion);
        comandaService.agregarAlPedido(dto, pedido);
        sesion.setAttribute(PEDIDO, pedido);
        sesion.setAttribute(PEDIDO_MESA, dto.getIdMesaBox());
        return "redirect:/comanda/formulario";
    }

    /** Botón "Registrar". */
    @PostMapping("/formulario")
    public String registrar(@SessionAttribute("usuario") Usuario usuario, HttpSession sesion, RedirectAttributes redirect) {
        ComandaPedido comanda = comandaService.registrarComanda((Long) sesion.getAttribute(PEDIDO_MESA),
                pedido(sesion), usuario.getCorreo());
        sesion.removeAttribute(PEDIDO);
        sesion.removeAttribute(PEDIDO_MESA);
        redirect.addFlashAttribute("ok", "Comanda registrada correctamente");
        redirect.addFlashAttribute("registrada", comanda.getDescripcion());
        return "redirect:/comanda/formulario";
    }

    @PostMapping("/formulario/vaciar")
    public String vaciar(HttpSession sesion) {
        sesion.removeAttribute(PEDIDO);
        sesion.removeAttribute(PEDIDO_MESA);
        return "redirect:/comanda/formulario";
    }

    @SuppressWarnings("unchecked")
    private List<CantidadProductoDTO> pedido(HttpSession sesion) {
        Object pedido = sesion.getAttribute(PEDIDO);
        return pedido == null ? new ArrayList<>() : (List<CantidadProductoDTO>) pedido;
    }

    private String vistaFormulario(Model model, HttpSession sesion) {
        model.addAttribute("mesas", comandaService.listarMesasBoxes());
        model.addAttribute("catalogo", comandaService.listarCatalogo());   // grilla "Catálogo"
        model.addAttribute("productos", comandaService.productosPorId());
        model.addAttribute("pedido", pedido(sesion));
        return "comanda/formulario";
    }

    // ---------- Actualizar Comanda ----------

    @GetMapping("/liquidar")
    public String liquidar(@RequestParam(required = false) Long id, Model model) {
        ActualizarComandaDTO dto = new ActualizarComandaDTO();
        dto.setIdComanda(id);
        model.addAttribute("cambio", dto);
        return vistaLiquidar(model);
    }

    @PostMapping("/liquidar")
    public String actualizar(@Valid @ModelAttribute("cambio") ActualizarComandaDTO dto, BindingResult errores,
                             @SessionAttribute("usuario") Usuario usuario, Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vistaLiquidar(model);                   // ¿Hay campos obligatorios vacíos? -> sí
        }
        comandaService.actualizarComanda(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Comanda actualizada correctamente");
        return "redirect:/comanda/liquidar";
    }

    private String vistaLiquidar(Model model) {
        model.addAttribute("comandas", comandaService.listarComandas());   // grilla "Comandas"
        model.addAttribute("metodos", comandaService.listarMetodosPago());
        model.addAttribute("productos", comandaService.productosPorId());
        return "comanda/liquidar";
    }
}
