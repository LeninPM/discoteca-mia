package com.miaclub.model.repository;

import com.miaclub.model.entity.OrdenCompra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface IOrdenCompraRepository extends JpaRepository<OrdenCompra, Long> {

    List<OrdenCompra> findAllByOrderByIdOrdenDesc();

    List<OrdenCompra> findByEstadoInOrderByIdOrdenDesc(Collection<String> estados);

    /** Consultar Orden de Compra por rango de fechas. */
    List<OrdenCompra> findByFechaBetweenOrderByIdOrdenDesc(LocalDate inicio, LocalDate fin);
}
