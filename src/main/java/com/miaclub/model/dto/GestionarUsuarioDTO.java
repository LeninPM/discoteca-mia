package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Datos del formulario de "Gestionar usuarios" (usuario elegido en la grilla). */
@Getter
@Setter
public class GestionarUsuarioDTO {

    @NotNull(message = "Complete todos los campos")
    private Long idUsuario;

    @NotBlank(message = "Complete todos los campos")
    private String nombres;

    @NotBlank(message = "Complete todos los campos")
    private String dni;

    @NotBlank(message = "Complete todos los campos")
    private String correo;

    @NotBlank(message = "Complete todos los campos")
    private String estado;

    @NotBlank(message = "Complete todos los campos")
    private String rol;
}
