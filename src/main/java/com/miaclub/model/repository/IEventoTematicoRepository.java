package com.miaclub.model.repository;

import com.miaclub.model.entity.EventoTematico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface IEventoTematicoRepository extends JpaRepository<EventoTematico, Long> {

    List<EventoTematico> findAllByOrderByFechaAsc();

    boolean existsByNombreIgnoreCaseAndFecha(String nombre, LocalDate fecha);

    boolean existsByNombreIgnoreCase(String nombre);

    /**
     * Registrar Ingreso de Aforo: carga el evento y obliga a subir su versión al terminar. Así, si dos guardias
     * registran ingresos a la vez cuando queda un solo espacio, el segundo falla en vez de superar el aforo.
     */
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.OPTIMISTIC_FORCE_INCREMENT)
    @org.springframework.data.jpa.repository.Query("select e from EventoTematico e where e.idEvento = :idEvento")
    java.util.Optional<EventoTematico> buscarParaIngreso(@org.springframework.data.repository.query.Param("idEvento") Long idEvento);
}
