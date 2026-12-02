package com.miaclub.model.repository;

import com.miaclub.model.entity.EventoTematico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface IEventoTematicoRepository extends JpaRepository<EventoTematico, Long> {

    List<EventoTematico> findAllByOrderByFechaAsc();

    boolean existsByNombreIgnoreCaseAndFecha(String nombre, LocalDate fecha);
}
