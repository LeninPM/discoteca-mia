package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Datos del formulario "Actualizar estado de mesa". */
@Getter
@Setter
public class ActualizarEstadoDeMesaDTO {

    @NotNull(message = "Complete todos los campos")
    private Long idMesaBox;

    @NotBlank(message = "Complete todos los campos")
    private String nuevoEstado;
}
