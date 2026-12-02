package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Datos del formulario "Actualizar estado de evento". */
@Getter
@Setter
public class ActualizarEstadoDeEventoDTO {

    @NotNull(message = "Seleccione un evento")
    private Long idEvento;

    @NotBlank(message = "Debe seleccionar un nuevo estado")
    private String nuevoEstado;
}
