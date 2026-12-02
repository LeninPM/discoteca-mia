package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/** Datos del formulario "Registrar transacción". */
@Getter
@Setter
public class RegistrarTransaccionDTO {

    /** [verificar] El DAS no tiene la decisión de campos vacíos; se usa el mensaje de los demás CUS. */
    @NotNull(message = "Complete todos los campos")
    private Long idComanda;

    @NotBlank(message = "Complete todos los campos")
    private String metodoPago;

    @NotNull(message = "Complete todos los campos")
    private BigDecimal monto;
}
