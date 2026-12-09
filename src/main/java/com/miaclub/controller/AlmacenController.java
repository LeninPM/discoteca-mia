package com.miaclub.controller;

import com.miaclub.model.dto.ConsultarStockDTO;
import com.miaclub.model.dto.RegistrarIngresoDeProductoDTO;
import com.miaclub.model.dto.RegistrarMovimientoDeAlmacenDTO;
import com.miaclub.model.entity.MovimientoAlmacen;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.IAlmacenService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/** CUS Consultar Stock, Registrar Ingreso de Producto y Registrar Movimiento de Almacén. */
@Controller
@RequestMapping("/abastecimiento")
public class AlmacenController {

    private final IAlmacenService almacenService;

    public AlmacenController(IAlmacenService almacenService) {
        this.almacenService = almacenService;
    }

    // ---------- Consultar Stock ----------

    /** volver=orden si lo invocó Registrar Orden de Compra (<<include>>). */
    @GetMapping("/stock")
    public String stock(@RequestParam(required = false) String volver, Model model) {
        model.addAttribute("volver", volver);
        model.addAttribute("criterios", new ConsultarStockDTO());
        model.addAttribute("categorias", almacenService.listarCategorias());
        return "abastecimiento/stock";
    }

    @PostMapping("/stock")
    public String buscarStock(@ModelAttribute("criterios") ConsultarStockDTO dto,
                              @RequestParam(required = false) String volver, Model model) {
        model.addAttribute("volver", volver);
        model.addAttribute("productos", almacenService.consultarStock(dto));   // grilla "Productos"
        model.addAttribute("categorias", almacenService.listarCategorias());
        return "abastecimiento/stock";
    }

    // ---------- Registrar Ingreso de Producto ----------

    /** Al elegir la orden en el cuadro combinado se vuelve a cargar con su grilla "Detalle". */
    @GetMapping("/ingreso-producto")
    public String ingreso(@RequestParam(required = false) Long idOrden, Model model) {
        RegistrarIngresoDeProductoDTO dto = new RegistrarIngresoDeProductoDTO();
        if (idOrden != null) {
            dto.setIdOrden(idOrden);
            dto.setRecibidos(almacenService.filasRecibido(idOrden));
        }
        model.addAttribute("ingreso", dto);
        return vistaIngreso(model, idOrden);
    }

    @PostMapping("/ingreso-producto")
    public String registrarIngreso(@Valid @ModelAttribute("ingreso") RegistrarIngresoDeProductoDTO dto,
                                   BindingResult errores, @SessionAttribute("usuario") Usuario usuario, Model model,
                                   RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vistaIngreso(model, dto.getIdOrden());  // ¿Hay campos obligatorios vacíos? -> sí
        }
        almacenService.registrarIngreso(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Ingreso registrado correctamente");
        return "redirect:/abastecimiento/ingreso-producto";
    }

    private String vistaIngreso(Model model, Long idOrden) {
        model.addAttribute("ordenes", almacenService.listarOrdenesPorRecibir());
        model.addAttribute("productos", almacenService.productosPorId());
        if (idOrden != null) {
            model.addAttribute("orden", almacenService.buscarOrden(idOrden));
        }
        return "abastecimiento/ingreso-producto";
    }

    // ---------- Registrar Movimiento de Almacén ----------

    @GetMapping("/movimiento")
    public String movimiento(Model model) {
        model.addAttribute("movimiento", new RegistrarMovimientoDeAlmacenDTO());
        return vistaMovimiento(model);
    }

    @PostMapping("/movimiento")
    public String registrarMovimiento(@Valid @ModelAttribute("movimiento") RegistrarMovimientoDeAlmacenDTO dto,
                                      BindingResult errores, @SessionAttribute("usuario") Usuario usuario, Model model,
                                      RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vistaMovimiento(model);                 // ¿Hay campos obligatorios vacíos? -> sí
        }
        almacenService.registrarMovimiento(dto, usuario.getCorreo());
        redirect.addFlashAttribute("ok", "Movimiento registrado correctamente");
        return "redirect:/abastecimiento/movimiento";
    }

    private String vistaMovimiento(Model model) {
        model.addAttribute("productos", almacenService.listarProductos());
        model.addAttribute("tipos", List.of(MovimientoAlmacen.ENTRADA, MovimientoAlmacen.SALIDA));
        return "abastecimiento/movimiento";
    }
}
