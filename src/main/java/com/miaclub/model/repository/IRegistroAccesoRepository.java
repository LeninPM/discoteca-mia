package com.miaclub.model.repository;

import com.miaclub.model.entity.RegistroAcceso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IRegistroAccesoRepository extends JpaRepository<RegistroAcceso, Long> {

    /** Aforo actual del evento: clientes que ya ingresaron. */
    long countByIdEvento(Long idEvento);

    /** Ingresos del evento; si se indica promotor, solo los de sus invitados. */
    @Query("""
            select a from RegistroAcceso a
            where a.idEvento = :idEvento
              and (:idPromotor is null or exists (select i from RegistroInvitados i
                                                  where i.idInvitado = a.idInvitado and i.idPromotor = :idPromotor))
            order by a.fechaHoraIngreso desc""")
    List<RegistroAcceso> buscarIngresos(@Param("idEvento") Long idEvento, @Param("idPromotor") Long idPromotor);

    /** Consultar ingresos registrados del promotor (Registrar Comisiones). */
    @Query("""
            select count(a) from RegistroAcceso a
            where a.idEvento = :idEvento
              and exists (select i from RegistroInvitados i where i.idInvitado = a.idInvitado and i.idPromotor = :idPromotor)""")
    long contarIngresosDelPromotor(@Param("idEvento") Long idEvento, @Param("idPromotor") Long idPromotor);
}
