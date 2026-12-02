package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Datos del formulario "Registrar reclamo". */
@Getter
@Setter
public class RegistrarReclamoDTO {

    /** [verificar] Ingreso elegido en la grilla "Ingresos": se toma la orden de compra. */
    @NotNull(message = "Complete todos los campos")
    private Long idOrden;

    @NotBlank(message = "Complete todos los campos")
    private String tipo;

    @NotBlank(message = "Complete todos los campos")
    private String descripcion;
}
