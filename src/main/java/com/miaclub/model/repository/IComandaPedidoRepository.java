package com.miaclub.model.repository;

import com.miaclub.model.entity.ComandaPedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IComandaPedidoRepository extends JpaRepository<ComandaPedido, Long> {

    List<ComandaPedido> findAllByOrderByIdComandaDesc();

    List<ComandaPedido> findByEstadoOrderByIdComandaDesc(String estado);
}
