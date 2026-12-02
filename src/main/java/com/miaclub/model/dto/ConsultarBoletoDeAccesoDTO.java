package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/** Criterio del formulario de Consultar Boleto de Acceso. */
@Getter
@Setter
public class ConsultarBoletoDeAccesoDTO {

    @NotBlank(message = "Ingrese el código del boleto")
    private String codigo;
}
