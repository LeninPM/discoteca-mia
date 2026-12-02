package com.miaclub.model.repository;

import com.miaclub.model.entity.LogAuditoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ILogAuditoriaRepository extends JpaRepository<LogAuditoria, Long> {

    List<LogAuditoria> findByFechaBetweenOrderByFechaDesc(LocalDateTime desde, LocalDateTime hasta);

    List<LogAuditoria> findByUsuarioAndFechaBetweenOrderByFechaDesc(String usuario, LocalDateTime desde, LocalDateTime hasta);
}
