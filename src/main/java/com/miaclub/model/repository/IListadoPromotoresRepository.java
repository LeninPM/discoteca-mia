package com.miaclub.model.repository;

import com.miaclub.model.entity.ListadoPromotores;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface IListadoPromotoresRepository extends JpaRepository<ListadoPromotores, Long> {

    boolean existsByIdEventoAndIdPromotorIn(Long idEvento, Collection<Long> idPromotores);

    List<ListadoPromotores> findByIdEvento(Long idEvento);
}
