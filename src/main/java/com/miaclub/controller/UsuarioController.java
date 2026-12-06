package com.miaclub.controller;

import com.miaclub.model.dto.GestionarUsuarioDTO;
import com.miaclub.model.dto.RegistrarUsuarioDTO;
import com.miaclub.model.dto.RestablecerContrasenaAdminDTO;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.IUsuarioService;
import com.miaclub.model.service.IAutenticacionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CUS Registrar Usuario y Gestionar Usuario. */
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final IUsuarioService usuarioService;
    private final IAutenticacionService autenticacionService;

    public UsuarioController(IUsuarioService usuarioService, IAutenticacionService autenticacionService) {
        this.usuarioService = usuarioService;
        this.autenticacionService = autenticacionService;
    }

    // ---------- Registrar Usuario (enlace "Registrarse" del login, sin sesión) ----------

    @GetMapping("/registro")
    public String formularioRegistro(Model model) {
        model.addAttribute("registro", new RegistrarUsuarioDTO());
        return "usuarios/registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("registro") RegistrarUsuarioDTO dto, BindingResult errores,
                            RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return "usuarios/registro";                        // ¿Hay campos obligatorios vacíos? -> sí
        }
        usuarioService.registrarUsuario(dto);
        redirect.addFlashAttribute("ok", "Usuario registrado correctamente");
        return "redirect:/login";
    }

    // ---------- Gestionar Usuario ----------

    @GetMapping("/gestion")
    public String gestion(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("seleccionado", id == null ? new GestionarUsuarioDTO() : usuarioService.buscarParaGestion(id));
        return vistaGestion(model);
    }

    @PostMapping("/gestion")
    public String actualizar(@Valid @ModelAttribute("seleccionado") GestionarUsuarioDTO dto, BindingResult errores,
                             @SessionAttribute("usuario") Usuario administrador, Model model,
                             RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return vistaGestion(model);                        // ¿Hay campos obligatorios vacíos? -> sí
        }
        usuarioService.actualizarUsuario(dto, administrador.getCorreo());
        redirect.addFlashAttribute("ok", "Usuario actualizado correctamente");
        return "redirect:/usuarios/gestion?id=" + dto.getIdUsuario();
    }

    // ---------- Restablecimiento asistido de contraseña (Administrador de Sistemas) ----------

    @GetMapping("/gestion/{id}/restablecer-contrasena")
    public String formularioRestablecer(@PathVariable Long id, Model model) {
        model.addAttribute("idUsuario", id);
        model.addAttribute("restablecimiento", new RestablecerContrasenaAdminDTO());
        model.addAttribute("correoObjetivo", usuarioService.buscarParaGestion(id).getCorreo());
        return "usuarios/restablecer-contrasena-admin";
    }

    @PostMapping("/gestion/restablecer-contrasena")
    public String restablecer(@RequestParam Long idUsuario,
                              @Valid @ModelAttribute("restablecimiento") RestablecerContrasenaAdminDTO dto,
                              BindingResult errores,
                              @SessionAttribute("usuario") Usuario administrador,
                              Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            model.addAttribute("idUsuario", idUsuario);
            model.addAttribute("correoObjetivo", usuarioService.buscarParaGestion(idUsuario).getCorreo());
            return "usuarios/restablecer-contrasena-admin";
        }
        autenticacionService.restablecerContrasenaPorAdministrador(idUsuario, dto.getNuevaContrasena(),
                dto.getConfirmarContrasena(), administrador.getCorreo());
        redirect.addFlashAttribute("ok", "Contraseña restablecida por el Administrador de Sistemas");
        return "redirect:/usuarios/gestion?id=" + idUsuario;
    }

    private String vistaGestion(Model model) {
        model.addAttribute("usuarios", usuarioService.listarUsuarios());   // grilla "Usuarios"
        model.addAttribute("roles", Usuario.ROLES);
        model.addAttribute("estados", Usuario.ESTADOS);
        return "usuarios/gestion";
    }
}
