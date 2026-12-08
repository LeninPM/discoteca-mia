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
import org.springframework.web.bind.annotation.RequestParam;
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

    // ---------- Iniciar Sesión de clientes y acceso del personal ----------

    @GetMapping("/login")
    public String formulario(@RequestParam(name = "expirada", required = false) String expirada, Model model) {
        prepararLogin(model, false);
        if (expirada != null) {
            model.addAttribute("error", "La sesión finalizó. Inicia sesión nuevamente.");
        }
        return "login";
    }

    @GetMapping("/personal")
    public String formularioPersonal(Model model) {
        prepararLogin(model, true);
        return "login";
    }

    @PostMapping("/login")
    public String iniciarSesionCliente(@Valid @ModelAttribute("credenciales") IniciarSesionDTO dto,
                                       BindingResult errores, HttpServletRequest request, Model model,
                                       RedirectAttributes redirect) {
        return procesarInicio(dto, errores, request, model, redirect, false);
    }

    @PostMapping("/personal")
    public String iniciarSesionPersonal(@Valid @ModelAttribute("credenciales") IniciarSesionDTO dto,
                                        BindingResult errores, HttpServletRequest request, Model model,
                                        RedirectAttributes redirect) {
        return procesarInicio(dto, errores, request, model, redirect, true);
    }

    private String procesarInicio(IniciarSesionDTO dto, BindingResult errores, HttpServletRequest request,
                                  Model model, RedirectAttributes redirect, boolean personal) {
        if (errores.hasErrors()) {
            prepararLogin(model, personal);
            return "login";
        }
        Usuario usuario = autenticacionService.iniciarSesion(dto);
        boolean esCliente = Usuario.CLIENTE.equals(usuario.getRol());
        if (personal == esCliente) {
            throw new com.miaclub.model.exception.ReglaNegocioException(personal
                    ? "Esta opción es exclusiva para el personal" : "Use Acceso al personal para ingresar");
        }
        request.getSession();
        request.changeSessionId();
        request.getSession().setAttribute("usuario", usuario);
        redirect.addFlashAttribute("ok", "Bienvenido usuario");
        return "redirect:/panel";
    }

    private void prepararLogin(Model model, boolean personal) {
        if (!model.containsAttribute("credenciales")) {   // si ya viene con errores, no se pisa
            model.addAttribute("credenciales", new IniciarSesionDTO());
        }
        model.addAttribute("personal", personal);
        model.addAttribute("accionLogin", personal ? "/personal" : "/login");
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
                               Model model, HttpSession sesion, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            model.addAttribute("paso", "recuperar");           // ¿Campo "Correo" vacío? -> sí
            return RECUPERAR;
        }
        String codigo = autenticacionService.enviarCodigo(dto);   // ¿El correo está registrado?
        sesion.setAttribute("correoRecuperacion", dto.getCorreo().trim());
        redirect.addFlashAttribute("codigoSimulado", codigo);  // correo simulado: el código se muestra en pantalla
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

    /** Menú interno filtrado por el rol autenticado. */
    @GetMapping("/panel")
    public String menuPrincipal() {
        return "index";
    }

    /** Cierre de sesión: invalida la sesión y elimina el contexto de autenticación. */
    @PostMapping("/logout")
    public String cerrarSesion(HttpSession sesion) {
        sesion.invalidate();
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
        return "redirect:/";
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

}
