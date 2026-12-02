package com.miaclub.model.service;

import com.miaclub.model.dto.ConsultarCatalogoDTO;
import com.miaclub.model.entity.ListadoProducto;

import java.util.List;

public interface ICatalogoService {

    List<String> listarCategorias();

    /** Grilla "Catálogo": productos de la categoría con stock. */
    List<ListadoProducto> consultarCatalogo(ConsultarCatalogoDTO dto);
}
