package com.miaclub.model.repository;

import com.miaclub.model.entity.MesaBox;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IMesaBoxRepository extends JpaRepository<MesaBox, Long> {

    List<MesaBox> findAllByOrderByIdMesaBoxAsc();

    /** [verificar] Libre para un evento = no tiene reserva vigente en ese evento y no está en mantenimiento. */
    @Query("""
            select m from MesaBox m
            where m.estado <> 'Mantenimiento'
              and not exists (select r from ReservaBox r where r.idMesaBox = m.idMesaBox and r.idEvento = :idEvento
                              and (r.estado is null or r.estado <> 'Anulada'))
            order by m.idMesaBox""")
    List<MesaBox> buscarLibresParaEvento(@Param("idEvento") Long idEvento);
}
