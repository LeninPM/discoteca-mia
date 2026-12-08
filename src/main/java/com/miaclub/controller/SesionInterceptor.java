package com.miaclub.controller;

import com.miaclub.model.entity.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.support.RequestContextUtils;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * Revisa cada pantalla antes de abrirla: sin sesión manda a /login, y con sesión
 * solo deja entrar a las pantallas de su rol. Lo usa también layout.html para armar el menú.
 */
@Component
public class SesionInterceptor implements HandlerInterceptor, WebMvcConfigurer {

    /** Pantallas para cualquier usuario con sesión. */
    private static final Set<String> COMUNES = Set.of("/panel", "/logout", "/usuarios/cambiar-contrasena");
    /** Rutas públicas de la landing y autenticación; no requieren sesión. */
    private static final Set<String> PUBLICAS = Set.of("/", "/login", "/personal", "/usuarios/registro");

    /** Roles habilitados en el alcance actual. */
    private static final Set<String> RESERVAS = Set.of("Encargado de Reservas");
    private static final Set<String> RESERVAS_Y_CLIENTE = Set.of("Encargado de Reservas", Usuario.CLIENTE);
    private static final Set<String> SISTEMAS = Set.of("Administrador de Sistemas");
    private static final Set<String> SEGURIDAD = Set.of("Seguridad");

    /** Rutas habilitadas: reservas, acceso/aforo y administración de seguridad. */
    private static final Map<String, Set<String>> PERMISOS = Map.ofEntries(
            Map.entry("/usuarios/gestion", SISTEMAS),
            Map.entry("/auditoria/lista", SISTEMAS),
            Map.entry("/reservas/abono", RESERVAS_Y_CLIENTE),
            Map.entry("/reservas/registrar", RESERVAS_Y_CLIENTE),
            Map.entry("/reservas/registrar/disponibilidad", RESERVAS_Y_CLIENTE),
            Map.entry("/reservas/disponibilidad", RESERVAS_Y_CLIENTE),
            Map.entry("/reservas/estado-mesa", RESERVAS),
            Map.entry("/acceso/boleto", SEGURIDAD),
            Map.entry("/acceso/invitados", SEGURIDAD),
            Map.entry("/acceso/ingreso", SEGURIDAD)
    );

    /** Pantallas sin sesión: Iniciar Sesión y Registrar Usuario. */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).excludePathPatterns("/", "/login", "/personal", "/error", "/usuarios/registro",
                "/usuarios/recuperar-contrasena", "/usuarios/recuperar-contrasena/**",
                "/img/**", "/css/**", "/js/**", "/favicon.ico");   // logo del layout (también en el login, sin sesión)
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        String ruta = (String) request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        if (ruta != null && PUBLICAS.contains(ruta)) {
            return true;
        }
        HttpSession sesion = request.getSession(false);
        Usuario usuario = sesion == null ? null : (Usuario) sesion.getAttribute("usuario");
        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        // Ruta que Spring encontró para esta petición (p. ej. "/reservas/abono"); si no hay, no se permite
        if (ruta == null || !puedeVer(usuario, ruta)) {
            RequestContextUtils.getOutputFlashMap(request).put("error", "No tiene permiso para esta opción"); // [verificar] mensaje
            RequestContextUtils.saveOutputFlashMap("/panel", request, response);
            response.sendRedirect(request.getContextPath() + "/panel");
            return false;
        }
        return true;
    }

    public boolean puedeVer(Usuario usuario, String ruta) {
        return COMUNES.contains(ruta) || PERMISOS.getOrDefault(ruta, Set.of()).contains(usuario.getRol());
    }
}
