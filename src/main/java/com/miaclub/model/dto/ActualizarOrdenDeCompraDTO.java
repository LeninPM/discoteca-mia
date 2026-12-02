package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Datos del formulario de Actualizar Orden de Compra (orden elegida en la grilla "Órdenes pendientes"). */
@Getter
@Setter
public class ActualizarOrdenDeCompraDTO {

    @NotNull(message = "Complete todos los campos")
    private Long idOrden;

    /** Autorizada o Rechazada. */
    @NotBlank(message = "Complete todos los campos")
    private String estado;
}
