package com.miaclub.model.repository;

import com.miaclub.model.entity.ReservaBox;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IReservaBoxRepository extends JpaRepository<ReservaBox, Long> {

    /** Reserva vigente (no anulada) del box o mesa en ese evento. */
    boolean existsByIdEventoAndIdMesaBoxAndEstadoNot(Long idEvento, Long idMesaBox, String estado);

    /** Actualizar Estado de Evento: reservas que se anulan si el evento se cancela. */
    List<ReservaBox> findByIdEventoAndEstadoNot(Long idEvento, String estado);
}
