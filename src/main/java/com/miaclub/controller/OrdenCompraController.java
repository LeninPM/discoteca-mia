package com.miaclub.controller;

import com.miaclub.model.dto.ActualizarOrdenDeCompraDTO;
import com.miaclub.model.dto.ConsultarOrdenDeCompraDTO;
import com.miaclub.model.dto.RegistrarOrdenDeCompraDTO;
import com.miaclub.model.entity.OrdenCompra;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.IOrdenCompraService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/** CUS Registrar Orden de Compra, Actualizar Orden de Compra (misma plantilla) y Consultar Orden de Compra. */
@Controller
@RequestMapping("/abastecimiento")
public class OrdenCompraController {

    private final IOrdenCompraService ordenService;

    public OrdenCompraController(IOrdenCompraService ordenService) {
        this.ordenService = ordenService;
    }

    // ---------- Registrar Orden de Compra (Encargado de Almacén) ----------

    /** productos llega de Consultar Stock (su <<include>>): se sugiere la cantidad para llegar al stock mínimo. */
    @GetMapping("/orden")
    public String formulario(@RequestParam(required = false) List<Long> productos, Model model) {
        RegistrarOrdenDeCompraDTO dto = new RegistrarOrdenDeCompraDTO();
        dto.setLineas(ordenService.filasDetalle());
        if (productos != null) {
            var porId = ordenService.productosPorId();
            dto.getLineas().stream().filter(l -> productos.contains(l.getIdProducto())).forEach(l -> {
                var p = porId.get(l.getIdProducto());
                l.setCantidad(Math.max(p.getStockMinimo() - p.getStockActual(), 1));
            });
        }
        model.addAttribute("registro", dto);
        return vista(model);
    }

    @PostMapping("/orden")
    public String registrar(@Valid @ModelAttribute("registro") RegistrarOrdenDeCompraDTO dto, BindingResult errores,
                            @SessionAttribute("usuario") Usuario usuario, Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vista(model);                           // ¿Hay campos obligatorios vacíos? -> sí
        }
        ordenService.registrarOrden(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Orden de compra registrada correctamente");
        return "redirect:/abastecimiento/orden";
    }

    // ---------- Actualizar Orden de Compra (Administrador General) ----------

    @GetMapping("/orden/actualizar")
    public String formularioActualizar(@RequestParam(required = false) Long id, Model model) {
        ActualizarOrdenDeCompraDTO dto = new ActualizarOrdenDeCompraDTO();
        dto.setIdOrden(id);
        model.addAttribute("cambio", dto);
        model.addAttribute("ordenes", ordenService.listarOrdenes());   // grilla "Órdenes pendientes"
        model.addAttribute("estados", List.of(OrdenCompra.AUTORIZADA, OrdenCompra.RECHAZADA));
        return vista(model);
    }

    @PostMapping("/orden/actualizar")
    public String actualizar(@Valid @ModelAttribute("cambio") ActualizarOrdenDeCompraDTO dto, BindingResult errores,
                             @SessionAttribute("usuario") Usuario usuario, Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            model.addAttribute("ordenes", ordenService.listarOrdenes());
            model.addAttribute("estados", List.of(OrdenCompra.AUTORIZADA, OrdenCompra.RECHAZADA));
            return vista(model);
        }
        ordenService.actualizarOrden(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Orden actualizada correctamente");
        return "redirect:/abastecimiento/orden/actualizar";
    }

    private String vista(Model model) {
        model.addAttribute("proveedores", ordenService.listarProveedores());
        model.addAttribute("productos", ordenService.productosPorId());
        return "abastecimiento/orden-form";
    }

    // ---------- Consultar Orden de Compra ----------

    /** volver=autorizar (Actualizar Orden de Compra) o volver=ingreso (Registrar Ingreso de Producto): <<include>>. */
    @GetMapping("/ordenes")
    public String ordenes(@RequestParam(required = false) String volver, Model model) {
        model.addAttribute("volver", volver);
        model.addAttribute("criterios", new ConsultarOrdenDeCompraDTO());
        model.addAttribute("proveedores", ordenService.listarProveedores());
        return "abastecimiento/ordenes";
    }

    @PostMapping("/ordenes")
    public String buscar(@ModelAttribute("criterios") ConsultarOrdenDeCompraDTO dto,
                         @RequestParam(required = false) String volver, Model model) {
        model.addAttribute("volver", volver);
        model.addAttribute("resultado", ordenService.consultarOrdenes(dto));   // grilla "Órdenes de compra"
        model.addAttribute("proveedores", ordenService.listarProveedores());
        return "abastecimiento/ordenes";
    }
}
