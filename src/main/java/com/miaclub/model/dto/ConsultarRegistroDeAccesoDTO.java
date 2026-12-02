package com.miaclub.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Criterios del formulario de Consultar Registro de Acceso. El promotor es opcional (vacío = todos). */
@Getter
@Setter
public class ConsultarRegistroDeAccesoDTO {

    @NotNull(message = "Seleccione un evento")
    private Long idEvento;

    private Long idPromotor;
}
