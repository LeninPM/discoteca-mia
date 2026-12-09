package com.miaclub.controller;

import com.miaclub.model.dto.ConsultarCatalogoDTO;
import com.miaclub.model.service.ICatalogoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/** CUS Consultar Catálogo (actor Bartender). */
@Controller
@RequestMapping("/comanda/catalogo")
public class CatalogoController {

    private final ICatalogoService catalogoService;

    public CatalogoController(ICatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    /** volver=comanda si lo invocó Registrar Comanda (<<include>>). */
    @GetMapping
    public String formulario(@RequestParam(required = false) String volver, Model model) {
        model.addAttribute("volver", volver);
        model.addAttribute("criterio", new ConsultarCatalogoDTO());
        return vista(model);
    }

    @PostMapping
    public String buscar(@Valid @ModelAttribute("criterio") ConsultarCatalogoDTO dto, BindingResult errores,
                         @RequestParam(required = false) String volver, Model model) {
        model.addAttribute("volver", volver);
        if (!errores.hasErrors()) {                        // ¿Cuadro combinado "Categoría" vacío? -> no
            model.addAttribute("productos", catalogoService.consultarCatalogo(dto));   // grilla "Catálogo"
        }
        return vista(model);
    }

    private String vista(Model model) {
        model.addAttribute("categorias", catalogoService.listarCategorias());
        return "comanda/catalogo";
    }
}
