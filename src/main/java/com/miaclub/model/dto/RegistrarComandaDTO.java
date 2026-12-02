package com.miaclub.model.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/** Datos del botón "Agregar al pedido" de Registrar Comanda (mesa/box, producto y cantidad). */
@Getter
@Setter
public class RegistrarComandaDTO {

    @NotNull(message = "Complete todos los campos")
    private Long idMesaBox;

    /** Producto elegido en la grilla "Catálogo". */
    @NotNull(message = "Complete todos los campos")
    private Long idProducto;

    @NotNull(message = "Complete todos los campos")
    @Positive(message = "Complete todos los campos")
    private Integer cantidad;
}
