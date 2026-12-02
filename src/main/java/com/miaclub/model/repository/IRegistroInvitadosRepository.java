package com.miaclub.model.repository;

import com.miaclub.model.entity.RegistroInvitados;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IRegistroInvitadosRepository extends JpaRepository<RegistroInvitados, Long> {

    boolean existsByIdEventoAndDni(Long idEvento, String dni);

    long countByIdEventoAndIdPromotor(Long idEvento, Long idPromotor);

    List<RegistroInvitados> findByIdEventoAndIdPromotorOrderByFechaRegistroDesc(Long idEvento, Long idPromotor);

    /** Registrar Ingreso de Aforo: invitado del padrón con ese DNI en el evento (para la comisión del promotor). */
    java.util.Optional<RegistroInvitados> findFirstByIdEventoAndDni(Long idEvento, String dni);

    /** Consultar Lista de Invitados: por DNI exacto o parte del nombre. */
    @org.springframework.data.jpa.repository.Query("""
            select i from RegistroInvitados i
            where i.idEvento = :idEvento
              and (i.dni = :texto or lower(i.nombreCompleto) like lower(concat('%', :texto, '%')))
            order by i.nombreCompleto""")
    List<RegistroInvitados> buscarEnLista(@org.springframework.data.repository.query.Param("idEvento") Long idEvento,
                                          @org.springframework.data.repository.query.Param("texto") String texto);
}
