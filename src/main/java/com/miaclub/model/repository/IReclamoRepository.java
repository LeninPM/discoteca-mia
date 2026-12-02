package com.miaclub.model.repository;

import com.miaclub.model.entity.Reclamo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IReclamoRepository extends JpaRepository<Reclamo, Long> {

    boolean existsByIdOrden(Long idOrden);
}
