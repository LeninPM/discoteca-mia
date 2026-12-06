package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** Datos para restablecer una cuenta por intervención del Administrador de Sistemas. */
@Getter
@Setter
public class RestablecerContrasenaAdminDTO {
    @NotBlank(message = "Ingrese la nueva contraseña")
    @Size(min = 12, message = "La contraseña debe tener al menos 12 caracteres")
    private String nuevaContrasena;

    @NotBlank(message = "Confirme la nueva contraseña")
    private String confirmarContrasena;
}
