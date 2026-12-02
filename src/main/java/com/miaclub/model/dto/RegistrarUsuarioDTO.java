package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/** Datos del formulario "Registrar usuario". Las anotaciones son la decisión "¿Hay campos obligatorios vacíos?". */
@Getter
@Setter
public class RegistrarUsuarioDTO {

    @NotBlank(message = "Complete todos los campos")
    private String nombres;

    @NotBlank(message = "Complete todos los campos")
    private String dni;

    @NotBlank(message = "Complete todos los campos")
    private String correo;

    @NotBlank(message = "Complete todos los campos")
    private String contrasena;

    @NotBlank(message = "Complete todos los campos")
    private String confirmarContrasena;
}
