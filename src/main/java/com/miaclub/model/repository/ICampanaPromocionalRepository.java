package com.miaclub.model.repository;

import com.miaclub.model.entity.CampanaPromocional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ICampanaPromocionalRepository extends JpaRepository<CampanaPromocional, Long> {

    List<CampanaPromocional> findAllByOrderByFechaInicioDesc();

    boolean existsByIdEventoAndNombreIgnoreCase(Long idEvento, String nombre);

    boolean existsByIdEventoAndNombreIgnoreCaseAndIdCampanaNot(Long idEvento, String nombre, Long idCampana);

    /** Campaña más reciente del evento (descuento del padrón y comisión por promotor). */
    Optional<CampanaPromocional> findFirstByIdEventoOrderByIdCampanaDesc(Long idEvento);
}
