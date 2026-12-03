package com.miaclub.model.repository;

import com.miaclub.model.entity.ComprobanteAdelanto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Spring Data JPA genera la implementación: no se escribe SQL ni una clase Impl. */
public interface IComprobanteAdelantoRepository extends JpaRepository<ComprobanteAdelanto, Long> {

    /** Abonos que todavía no se usaron en una reserva (cuadro combinado "Abono"). */
    List<ComprobanteAdelanto> findByIdReservaIsNullOrderByFechaDesc();

    /** Abonos libres de un cliente. */
    List<ComprobanteAdelanto> findByIdReservaIsNullAndIdUsuarioOrderByFechaDesc(Long idUsuario);
}
