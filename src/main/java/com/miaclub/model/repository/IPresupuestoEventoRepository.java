package com.miaclub.model.repository;

import com.miaclub.model.entity.PresupuestoEvento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IPresupuestoEventoRepository extends JpaRepository<PresupuestoEvento, Long> {

    boolean existsByIdEvento(Long idEvento);

    List<PresupuestoEvento> findAllByOrderByIdPresupuestoDesc();
}
