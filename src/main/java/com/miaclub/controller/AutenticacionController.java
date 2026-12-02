package com.miaclub.controller;

import com.miaclub.model.dto.CambiarContrasenaDTO;
import com.miaclub.model.dto.IniciarSesionDTO;
import com.miaclub.model.dto.RecuperarContrasenaDTO;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.service.IAutenticacionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CUS Iniciar Sesión, Cambiar Contraseña y Recuperar Contraseña. */
@Controller
public class AutenticacionController {

    private static final String RECUPERAR = "usuarios/recuperar-contrasena";

    private final IAutenticacionService autenticacionService;

    public AutenticacionController(IAutenticacionService autenticacionService) {
        this.autenticacionService = autenticacionService;
    }

    // ---------- Iniciar Sesión ----------

    @GetMapping("/login")
    public String formulario(Model model) {
        model.addAttribute("credenciales", new IniciarSesionDTO());
        return "login";                                        // Mostrar formulario "Iniciar sesión"
    }

    @PostMapping("/login")
    public String iniciarSesion(@Valid @ModelAttribute("credenciales") IniciarSesionDTO dto, BindingResult errores,
                                HttpServletRequest request, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return "login";                                    // ¿Hay campos obligatorios vacíos? -> sí
        }
        Usuario usuario = autenticacionService.iniciarSesion(dto);   // ¿Correo y contraseña coinciden?
        request.getSession();
        request.changeSessionId();                             // id de sesión nuevo al ingresar (evita robo de sesión)
        request.getSession().setAttribute("usuario", usuario);
        redirect.addFlashAttribute("ok", "Bienvenido usuario");
        return "redirect:/";
    }

    /** Mostrar menú principal según el rol (el menú lo arma layout.html). */
    @GetMapping("/")
    public String menuPrincipal() {
        return "index";
    }

    /** [verificar] Cerrar sesión no está en el modelo; sin esto no se puede cambiar de usuario. */
    @PostMapping("/logout")
    public String cerrarSesion(HttpSession sesion) {
        sesion.invalidate();
        return "redirect:/login";
    }

    // ---------- Cambiar Contraseña ----------

    @GetMapping("/usuarios/cambiar-contrasena")
    public String formularioCambiar(Model model) {
        model.addAttribute("cambio", new CambiarContrasenaDTO());
        return "usuarios/cambiar-contrasena";
    }

    @PostMapping("/usuarios/cambiar-contrasena")
    public String cambiarContrasena(@Valid @ModelAttribute("cambio") CambiarContrasenaDTO dto, BindingResult errores,
                                    @SessionAttribute("usuario") Usuario usuario, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return "usuarios/cambiar-contrasena";
        }
        autenticacionService.cambiarContrasena(dto, usuario.getIdUsuario());
        redirect.addFlashAttribute("ok", "Contraseña actualizada correctamente");
        return "redirect:/usuarios/cambiar-contrasena";
    }

    // ---------- Recuperar Contraseña (dos formularios en la misma plantilla) ----------

    @GetMapping("/usuarios/recuperar-contrasena")
    public String formularioRecuperar(Model model) {
        model.addAttribute("recuperacion", new RecuperarContrasenaDTO());
        model.addAttribute("paso", "recuperar");               // Mostrar formulario "Recuperar contraseña"
        return RECUPERAR;
    }

    @PostMapping("/usuarios/recuperar-contrasena")
    public String enviarCodigo(@Validated(RecuperarContrasenaDTO.EnviarCodigo.class)
                               @ModelAttribute("recuperacion") RecuperarContrasenaDTO dto, BindingResult errores,
                               Model model, HttpSession sesion) {
        if (errores.hasErrors()) {
            model.addAttribute("paso", "recuperar");           // ¿Campo "Correo" vacío? -> sí
            return RECUPERAR;
        }
        autenticacionService.enviarCodigo(dto);                // ¿El correo está registrado?
        sesion.setAttribute("correoRecuperacion", dto.getCorreo().trim());
        return "redirect:/usuarios/recuperar-contrasena/verificar";
    }

    @GetMapping("/usuarios/recuperar-contrasena/verificar")
    public String formularioVerificar(Model model, HttpSession sesion) {
        if (sesion.getAttribute("correoRecuperacion") == null) {
            return "redirect:/usuarios/recuperar-contrasena";
        }
        model.addAttribute("recuperacion", new RecuperarContrasenaDTO());
        model.addAttribute("paso", "verificar");               // Mostrar formulario "Verificar código"
        return RECUPERAR;
    }

    @PostMapping("/usuarios/recuperar-contrasena/verificar")
    public String restablecer(@Validated(RecuperarContrasenaDTO.Restablecer.class)
                              @ModelAttribute("recuperacion") RecuperarContrasenaDTO dto, BindingResult errores,
                              Model model, HttpSession sesion, RedirectAttributes redirect) {
        String correo = (String) sesion.getAttribute("correoRecuperacion");
        if (correo == null) {
            return "redirect:/usuarios/recuperar-contrasena";
        }
        if (errores.hasErrors()) {
            model.addAttribute("paso", "verificar");           // ¿Hay campos obligatorios vacíos? -> sí
            return RECUPERAR;
        }
        autenticacionService.restablecerContrasena(dto, correo);
        sesion.removeAttribute("correoRecuperacion");
        redirect.addFlashAttribute("ok", "Contraseña restablecida");
        return "redirect:/login";                              // Mostrar formulario "Iniciar sesión"
    }
}
