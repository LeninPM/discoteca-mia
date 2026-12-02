package com.miaclub.controller;

import com.miaclub.model.exception.ReglaNegocioException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.support.RequestContextUtils;

/**
 * Un solo lugar para los errores de negocio de todo el sistema:
 * vuelve a la pantalla anterior y muestra el mensaje (los "Mostrar mensaje..." de los DAS).
 */
@ControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(ReglaNegocioException.class)
    public String reglaNegocio(ReglaNegocioException ex, HttpServletRequest request) {
        RequestContextUtils.getOutputFlashMap(request).put("error", ex.getMessage());
        return "redirect:" + request.getRequestURI();
    }
}
