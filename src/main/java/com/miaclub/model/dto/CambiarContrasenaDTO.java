package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/** Datos del formulario "Cambiar contraseña". */
@Getter
@Setter
public class CambiarContrasenaDTO {

    @NotBlank(message = "Complete todos los campos")
    private String contrasenaActual;

    @NotBlank(message = "Complete todos los campos")
    private String nuevaContrasena;

    @NotBlank(message = "Complete todos los campos")
    private String confirmarContrasena;
}
