package com.miaclub.controller;

import com.miaclub.model.exception.ReglaNegocioException;
import jakarta.servlet.http.HttpServletRequest;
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
     * Dos usuarios guardaron la misma fila a la vez (por ejemplo, doble clic en "Registrar" al cobrar una comanda).
     * La segunda operación se deshace por completo (rollback) gracias al @Version de la entidad.
     */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public String cambioSimultaneo(HttpServletRequest request) {
        return volver(request, CAMBIO_SIMULTANEO);
    }

    private String volver(HttpServletRequest request, String mensaje) {
        RequestContextUtils.getOutputFlashMap(request).put("error", mensaje);
        return "redirect:" + request.getRequestURI();
    }
}
