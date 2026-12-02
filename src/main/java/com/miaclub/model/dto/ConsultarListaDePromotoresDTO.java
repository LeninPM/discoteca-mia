package com.miaclub.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Criterios del formulario "Lista de promotores". El nombre es opcional. */
@Getter
@Setter
public class ConsultarListaDePromotoresDTO {

    @NotNull(message = "Seleccione un evento")
    private Long idEvento;

    private String promotor;
}
