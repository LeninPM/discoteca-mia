package com.miaclub.model.repository;

import com.miaclub.model.entity.MesaBox;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IMesaBoxRepository extends JpaRepository<MesaBox, Long> {

    List<MesaBox> findAllByOrderByIdMesaBoxAsc();

    /**
     * Registrar Reserva: carga la mesa y obliga a subir su versión al terminar, aunque su estado no cambie
     * (por ejemplo, si ya estaba "Reservada" para otro evento). Así, si dos reservas de la misma mesa llegan
     * a la vez, la segunda falla con un conflicto de versión en lugar de crear una doble reserva.
     */
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.OPTIMISTIC_FORCE_INCREMENT)
    @Query("select m from MesaBox m where m.idMesaBox = :idMesaBox")
    java.util.Optional<MesaBox> buscarParaReservar(@Param("idMesaBox") Long idMesaBox);

    /** [verificar] Libre para un evento = no tiene reserva vigente en ese evento y no está en mantenimiento. */
    @Query("""
            select m from MesaBox m
            where m.estado <> 'Mantenimiento'
              and not exists (select r from ReservaBox r where r.idMesaBox = m.idMesaBox and r.idEvento = :idEvento
                              and (r.estado is null or r.estado <> 'Anulada'))
            order by m.idMesaBox""")
    List<MesaBox> buscarLibresParaEvento(@Param("idEvento") Long idEvento);
}
