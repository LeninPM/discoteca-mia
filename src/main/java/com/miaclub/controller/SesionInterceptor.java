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
    private static final Set<String> COMUNES = Set.of("/", "/logout", "/usuarios/cambiar-contrasena");

    /** Pantalla -> roles (actores del modelo de CUS). Al hacer un CUS nuevo se agrega su línea aquí. */
    private static final Set<String> RESERVAS = Set.of("Encargado de Reservas");
    /** Registrar Reserva (y los CUS que incluye) también los usa el cliente: actor Usuario en la ECUS v5. */
    private static final Set<String> RESERVAS_Y_CLIENTE = Set.of("Encargado de Reservas", Usuario.CLIENTE);
    private static final Set<String> SISTEMAS = Set.of("Administrador de Sistemas");
    private static final Set<String> EVENTOS = Set.of("Administrador de Eventos");
    private static final Set<String> ALMACEN = Set.of("Encargado de Almacén");
    private static final Set<String> GENERAL = Set.of("Administrador General");
    private static final Set<String> BARTENDER = Set.of("Bartender");
    private static final Set<String> CAJERO = Set.of("Cajero");

    private static final Map<String, Set<String>> PERMISOS = Map.ofEntries(
            // Seguridad
            Map.entry("/usuarios/gestion", SISTEMAS),
            Map.entry("/auditoria/lista", SISTEMAS),
            // Reservas. [verificar] en el modelo de CUS, Registrar Abono solo tiene a la Entidad Financiera
            Map.entry("/reservas/abono", RESERVAS_Y_CLIENTE),
            Map.entry("/reservas/registrar", RESERVAS_Y_CLIENTE),
            Map.entry("/reservas/disponibilidad", RESERVAS_Y_CLIENTE),
            Map.entry("/reservas/estado-mesa", RESERVAS),
            // Eventos. [verificar] Actualizar Estado de Evento y Consultar Lista de Promotores no tienen actor en el modelo
            Map.entry("/eventos/registrar", EVENTOS),
            Map.entry("/eventos/lista", EVENTOS),
            Map.entry("/eventos/presupuesto", EVENTOS),
            Map.entry("/eventos/presupuesto/actualizar", EVENTOS),
            Map.entry("/eventos/envio", EVENTOS),
            Map.entry("/eventos/promotores", EVENTOS),
            Map.entry("/eventos/asignacion", EVENTOS),
            // Campañas. [verificar] Consultar Registro de Acceso y Registrar Comisiones no tienen actor en el modelo
            Map.entry("/campanas/formulario", EVENTOS),
            Map.entry("/campanas/formulario/actualizar", EVENTOS),
            Map.entry("/campanas/padron", Set.of("Promotor")),
            Map.entry("/campanas/registro-acceso", EVENTOS),
            Map.entry("/campanas/comisiones", EVENTOS),
            Map.entry("/campanas/liquidacion", EVENTOS),
            Map.entry("/campanas/liquidacion/actualizar", EVENTOS),
            Map.entry("/campanas/pago-comision", Set.of("Administrador General")),
            // Control de Acceso y Aforo
            Map.entry("/acceso/boleto", Set.of("Seguridad")),
            Map.entry("/acceso/invitados", Set.of("Seguridad")),
            Map.entry("/acceso/ingreso", Set.of("Seguridad")),
            // Abastecimiento. [verificar] Consultar Orden de Compra no tiene actor en el modelo
            Map.entry("/abastecimiento/stock", ALMACEN),
            Map.entry("/abastecimiento/orden", ALMACEN),
            Map.entry("/abastecimiento/orden/actualizar", GENERAL),
            Map.entry("/abastecimiento/ordenes", Set.of("Encargado de Almacén", "Administrador General")),
            Map.entry("/abastecimiento/ingreso-producto", ALMACEN),
            Map.entry("/abastecimiento/reclamo", ALMACEN),
            Map.entry("/abastecimiento/movimiento", ALMACEN),
            // Comanda
            Map.entry("/comanda/catalogo", BARTENDER),
            Map.entry("/comanda/formulario", BARTENDER),
            Map.entry("/comanda/formulario/agregar", BARTENDER),
            Map.entry("/comanda/formulario/vaciar", BARTENDER),
            Map.entry("/comanda/liquidar", CAJERO),
            Map.entry("/comanda/comprobante", CAJERO),
            Map.entry("/comanda/transaccion", CAJERO)
    );

    /** Pantallas sin sesión: Iniciar Sesión, Registrar Usuario y Recuperar Contraseña. */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).excludePathPatterns("/login", "/error", "/usuarios/registro",
                "/usuarios/recuperar-contrasena", "/usuarios/recuperar-contrasena/verificar",
                "/img/**");   // logo del layout (también en el login, sin sesión)
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        HttpSession sesion = request.getSession(false);
        Usuario usuario = sesion == null ? null : (Usuario) sesion.getAttribute("usuario");
        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        // Ruta que Spring encontró para esta petición (p. ej. "/reservas/abono"); si no hay, no se permite
        String ruta = (String) request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        if (ruta == null || !puedeVer(usuario, ruta)) {
            RequestContextUtils.getOutputFlashMap(request).put("error", "No tiene permiso para esta opción"); // [verificar] mensaje
            RequestContextUtils.saveOutputFlashMap("/", request, response);
            response.sendRedirect(request.getContextPath() + "/");
            return false;
        }
        return true;
    }

    public boolean puedeVer(Usuario usuario, String ruta) {
        return COMUNES.contains(ruta) || PERMISOS.getOrDefault(ruta, Set.of()).contains(usuario.getRol());
    }
}
