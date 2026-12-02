package com.miaclub.model.service.impl;

import com.miaclub.model.dto.ConsultarCatalogoDTO;
import com.miaclub.model.entity.ListadoProducto;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.repository.IListadoProductoRepository;
import com.miaclub.model.service.ICatalogoService;
import org.springframework.stereotype.Service;

import java.util.List;

/** Consulta: no publica OperacionRealizadaEvent. */
@Service
public class CatalogoServiceImpl implements ICatalogoService {

    private final IListadoProductoRepository productoRepository;

    public CatalogoServiceImpl(IListadoProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    public List<String> listarCategorias() {
        return productoRepository.listarCategorias();
    }

    @Override
    public List<ListadoProducto> consultarCatalogo(ConsultarCatalogoDTO dto) {
        List<ListadoProducto> productos =
                productoRepository.findByCategoriaAndStockActualGreaterThanOrderByNombreAsc(dto.getCategoria(), 0);
        if (productos.isEmpty()) {
            throw new ReglaNegocioException("No hay productos disponibles");   // ¿La consulta devolvió productos con stock? -> no
        }
        return productos;
    }
}
