package com.miaclub.observer;

import com.miaclub.model.entity.LogAuditoria;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.repository.ILogAuditoriaRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Patrón Observer: escucha las operaciones de todos los servicios y las guarda en tblLogAuditoria.
 * Corre en la misma transacción: si la operación falla, el log tampoco se guarda.
 */
@Component
public class LogAuditoriaObserver {

    private final ILogAuditoriaRepository logRepository;

    public LogAuditoriaObserver(ILogAuditoriaRepository logRepository) {
        this.logRepository = logRepository;
    }

    @EventListener
    public void registrar(OperacionRealizadaEvent evento) {
        logRepository.save(new LogAuditoria(evento.usuario(), evento.operacion(), evento.detalle()));
    }
}
