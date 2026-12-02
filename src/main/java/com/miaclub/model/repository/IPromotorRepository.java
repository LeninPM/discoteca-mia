package com.miaclub.model.repository;

import com.miaclub.model.entity.Promotor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IPromotorRepository extends JpaRepository<Promotor, Long> {

    List<Promotor> findAllByOrderByNombresAsc();

    boolean existsByIdUsuario(Long idUsuario);

    java.util.Optional<Promotor> findByIdUsuario(Long idUsuario);

    /**
     * Registrar Padrón de Invitados: el promotor de la sesión, obligando a subir su versión al terminar.
     * Así, si dos invitados se registran a la vez cuando queda un cupo, el segundo falla en vez de superarlo.
     */
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.OPTIMISTIC_FORCE_INCREMENT)
    @Query("select p from Promotor p where p.idUsuario = :idUsuario")
    java.util.Optional<Promotor> buscarParaPadron(@Param("idUsuario") Long idUsuario);

    /** Consultar Lista de Promotores: los asignados al evento, filtrados por nombre (vacío = todos). */
    @Query("""
            select p from Promotor p
            where exists (select a from ListadoPromotores a where a.idPromotor = p.idPromotor and a.idEvento = :idEvento)
              and lower(p.nombres) like lower(concat('%', :nombre, '%'))
            order by p.nombres""")
    List<Promotor> buscarAsignadosAlEvento(@Param("idEvento") Long idEvento, @Param("nombre") String nombre);
}
