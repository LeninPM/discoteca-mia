package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Datos del formulario "Actualizar comanda" (comanda elegida en la grilla "Comandas"). */
@Getter
@Setter
public class ActualizarComandaDTO {

    @NotNull(message = "Complete todos los campos")
    private Long idComanda;

    @NotBlank(message = "Complete todos los campos")
    private String metodoPago;
}
