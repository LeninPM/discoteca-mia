package com.miaclub.controller;

import com.miaclub.model.exception.ReglaNegocioException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.support.RequestContextUtils;

/**
 * Un solo lugar para los errores de negocio de todo el sistema:
 * vuelve a la pantalla anterior y muestra el mensaje (los "Mostrar mensaje..." de los DAS).
 */
@ControllerAdvice
public class ManejadorErrores {

    /** [verificar] Mensaje que no está en los DAS. */
    static final String CAMBIO_SIMULTANEO = "Otro usuario modificó estos datos al mismo tiempo. Revise e intente de nuevo";

    @ExceptionHandler(ReglaNegocioException.class)
    public String reglaNegocio(ReglaNegocioException ex, HttpServletRequest request) {
        return volver(request, ex.getMessage());
    }

    /**
     * Dos usuarios guardaron lo mismo a la vez (por ejemplo, doble clic en "Registrar" al cobrar una comanda).
     * La segunda operación se deshace por completo (rollback): por el @Version de la entidad o porque
     * chocó con una restricción única de la base (un reclamo por orden, un DNI por evento en el padrón).
     */
    @ExceptionHandler({ObjectOptimisticLockingFailureException.class, DataIntegrityViolationException.class})
    public String cambioSimultaneo(HttpServletRequest request) {
        return volver(request, CAMBIO_SIMULTANEO);
    }

    private String volver(HttpServletRequest request, String mensaje) {
        RequestContextUtils.getOutputFlashMap(request).put("error", mensaje);
        String volver = request.getParameter("volver");     // pantalla que invocó el <<include>>
        boolean valido = volver != null && volver.matches("[a-z]+");
        return "redirect:" + request.getRequestURI() + (valido ? "?volver=" + volver : "");
    }
}
