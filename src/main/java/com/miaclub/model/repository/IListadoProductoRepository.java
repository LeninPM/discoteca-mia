package com.miaclub.model.repository;

import com.miaclub.model.entity.ListadoProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IListadoProductoRepository extends JpaRepository<ListadoProducto, Long> {

    List<ListadoProducto> findAllByOrderByNombreAsc();

    /** Consultar Catálogo: productos de la categoría con stock. */
    List<ListadoProducto> findByCategoriaAndStockActualGreaterThanOrderByNombreAsc(String categoria, Integer stock);

    @Query("select distinct p.categoria from ListadoProducto p order by p.categoria")
    List<String> listarCategorias();

    /** Consultar Stock: por parte del nombre y/o categoría (vacío = no filtra). */
    @Query("""
            select p from ListadoProducto p
            where (:producto = '' or lower(p.nombre) like lower(concat('%', :producto, '%')))
              and (:categoria = '' or p.categoria = :categoria)
            order by p.nombre""")
    List<ListadoProducto> buscar(@Param("producto") String producto, @Param("categoria") String categoria);
}
