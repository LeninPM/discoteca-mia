package com.miaclub.model.repository;

import com.miaclub.model.entity.LiquidacionComision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ILiquidacionComisionRepository extends JpaRepository<LiquidacionComision, Long> {

    Optional<LiquidacionComision> findFirstByIdEventoAndIdPromotorAndEstado(Long idEvento, Long idPromotor, String estado);

    boolean existsByIdEventoAndIdPromotorAndEstadoIn(Long idEvento, Long idPromotor, Collection<String> estados);

    /** Grilla "Liquidaciones". */
    List<LiquidacionComision> findByEstadoInOrderByIdLiquidacionDesc(Collection<String> estados);
}
