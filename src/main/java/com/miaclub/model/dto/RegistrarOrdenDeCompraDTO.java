package com.miaclub.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/** Datos del formulario "Registrar orden de compra". Las filas sin cantidad no se piden. */
@Getter
@Setter
public class RegistrarOrdenDeCompraDTO {

    @NotNull(message = "Complete todos los campos")
    private Long idProveedor;

    /** Grilla "Detalle de compra": una fila por producto, columna "Cantidad". */
    private List<CantidadProductoDTO> lineas = new ArrayList<>();
}
