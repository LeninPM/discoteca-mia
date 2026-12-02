package com.miaclub.model.repository;

import com.miaclub.model.entity.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IProveedorRepository extends JpaRepository<Proveedor, Long> {

    List<Proveedor> findAllByOrderByRazonSocialAsc();
}
