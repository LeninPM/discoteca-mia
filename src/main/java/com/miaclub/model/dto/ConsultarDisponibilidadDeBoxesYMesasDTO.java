package com.miaclub.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Criterio del formulario "Disponibilidad de boxes y mesas". */
@Getter
@Setter
public class ConsultarDisponibilidadDeBoxesYMesasDTO {

    @NotNull(message = "Seleccione un evento")
    private Long idEvento;
}
