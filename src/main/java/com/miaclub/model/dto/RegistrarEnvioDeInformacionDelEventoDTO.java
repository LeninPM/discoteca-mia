package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Datos del formulario "Registrar envío de información del evento". */
@Getter
@Setter
public class RegistrarEnvioDeInformacionDelEventoDTO {

    /** Opción del cuadro combinado "Promotores" que envía a todos los asignados al evento. */
    public static final String TODOS = "TODOS";

    @NotNull(message = "Complete todos los campos")
    private Long idEvento;

    /** "TODOS" o el id de un promotor. */
    @NotBlank(message = "Complete todos los campos")
    private String promotores = TODOS;

    @NotBlank(message = "Complete todos los campos")
    private String medioEnvio;

    @NotBlank(message = "Complete todos los campos")
    private String mensaje;
}
