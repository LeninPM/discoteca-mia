package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * Datos de los dos formularios de Recuperar Contraseña. Cada formulario valida solo sus campos:
 * EnviarCodigo = "Recuperar contraseña" y Restablecer = "Verificar código".
 */
@Getter
@Setter
public class RecuperarContrasenaDTO {

    public interface EnviarCodigo { }
    public interface Restablecer { }

    @NotBlank(groups = EnviarCodigo.class, message = "Ingrese su correo electrónico")
    private String correo;

    @NotBlank(groups = Restablecer.class, message = "Complete todos los campos")
    private String codigo;

    @NotBlank(groups = Restablecer.class, message = "Complete todos los campos")
    private String nuevaContrasena;

    @NotBlank(groups = Restablecer.class, message = "Complete todos los campos")
    private String confirmarContrasena;
}
