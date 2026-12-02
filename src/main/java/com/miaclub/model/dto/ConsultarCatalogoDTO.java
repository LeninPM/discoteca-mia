package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/** Criterio de Consultar Catálogo. */
@Getter
@Setter
public class ConsultarCatalogoDTO {

    @NotBlank(message = "Seleccione una categoría")
    private String categoria;
}
