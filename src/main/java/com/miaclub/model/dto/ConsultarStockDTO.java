package com.miaclub.model.dto;

import lombok.Getter;
import lombok.Setter;

/** Criterios de Consultar Stock: basta "Producto" o "Categoría" (se revisa en el servicio). */
@Getter
@Setter
public class ConsultarStockDTO {

    private String producto;
    private String categoria;
}
