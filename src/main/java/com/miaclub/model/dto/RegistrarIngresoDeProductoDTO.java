package com.miaclub.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/** Datos del formulario "Registrar ingreso de producto". */
@Getter
@Setter
public class RegistrarIngresoDeProductoDTO {

    @NotNull(message = "Complete todos los campos")
    private Long idOrden;

    /** Grilla "Detalle": una fila por producto de la orden, columna "Recibido". */
    private List<CantidadProductoDTO> recibidos = new ArrayList<>();
}
