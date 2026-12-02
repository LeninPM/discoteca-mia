package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Datos del formulario "Registrar movimiento de almacén". */
@Getter
@Setter
public class RegistrarMovimientoDeAlmacenDTO {

    @NotNull(message = "Complete todos los campos")
    private Long idProducto;

    /** Entrada o Salida. */
    @NotBlank(message = "Complete todos los campos")
    private String tipo;

    @NotNull(message = "Complete todos los campos")
    private Integer cantidad;

    @NotBlank(message = "Complete todos los campos")
    private String motivo;
}
