package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/** Datos del formulario "Registrar ingreso de aforo". */
@Getter
@Setter
public class RegistrarIngresoDeAforoDTO {

    /** Código del boleto (QR) o DNI del cliente. */
    @NotBlank(message = "Ingrese el boleto o DNI")
    private String boletoODni;
}
