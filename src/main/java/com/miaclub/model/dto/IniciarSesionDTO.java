package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/** Datos del formulario "Iniciar sesión". Las anotaciones son la decisión "¿Hay campos obligatorios vacíos?". */
@Getter
@Setter
public class IniciarSesionDTO {

    @NotBlank(message = "Complete los campos obligatorios")
    private String correo;

    @NotBlank(message = "Complete los campos obligatorios")
    private String contrasena;
}
