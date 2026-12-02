package com.miaclub.model.service.impl;

import com.miaclub.model.dto.ActualizarPresupuestoDTO;
import com.miaclub.model.dto.ConceptoPresupuestoDTO;
import com.miaclub.model.dto.RegistrarPresupuestoDTO;
import com.miaclub.model.entity.PresupuestoEvento;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.EventoTematicoMapper;
import com.miaclub.model.mapper.PresupuestoEventoMapper;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IPresupuestoEventoRepository;
import com.miaclub.model.service.IPresupuestoService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class PresupuestoServiceImpl implements IPresupuestoService {

    private final IPresupuestoEventoRepository presupuestoRepository;
    private final IEventoTematicoRepository eventoRepository;
    private final PresupuestoEventoMapper mapper;
    private final EventoTematicoMapper eventoMapper;
    private final ApplicationEventPublisher eventos;

    public PresupuestoServiceImpl(IPresupuestoEventoRepository presupuestoRepository,
                                  IEventoTematicoRepository eventoRepository, PresupuestoEventoMapper mapper,
                                  EventoTematicoMapper eventoMapper, ApplicationEventPublisher eventos) {
        this.presupuestoRepository = presupuestoRepository;
        this.eventoRepository = eventoRepository;
        this.mapper = mapper;
        this.eventoMapper = eventoMapper;
        this.eventos = eventos;
    }

    @Override
    public Map<Long, String> listarEventos() {
        return eventoMapper.aOpciones(eventoRepository.findAllByOrderByFechaAsc());
    }

    @Override
    public List<PresupuestoEvento> listarPresupuestos() {
        return presupuestoRepository.findAllByOrderByIdPresupuestoDesc();
    }

    @Override
    @Transactional
    public PresupuestoEvento registrarPresupuesto(RegistrarPresupuestoDTO dto, String usuario) {
        if (conceptosIncompletos(dto.getConceptos())) {
            throw new ReglaNegocioException("Agregue al menos un concepto y el monto");
        }
        if (!montosMayoresACero(dto.getConceptos(), dto.getMontoTotal())) {
            throw new ReglaNegocioException("El monto no es válido");
        }
        if (presupuestoRepository.existsByIdEvento(dto.getIdEvento())) {
            throw new ReglaNegocioException("El evento ya cuenta con presupuesto");
        }
        if (!eventoRepository.existsById(dto.getIdEvento())) {
            throw new ReglaNegocioException("Agregue al menos un concepto y el monto");
        }
        PresupuestoEvento presupuesto = presupuestoRepository.save(mapper.aEntidad(dto));   // Registrar presupuesto del evento
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Presupuesto", usuario,
                "Presupuesto N.° " + presupuesto.getIdPresupuesto() + " - S/ " + presupuesto.getMontoTotal()));
        return presupuesto;
    }

    @Override
    public ActualizarPresupuestoDTO buscarParaActualizar(Long idPresupuesto) {
        return presupuestoRepository.findById(idPresupuesto).map(mapper::aActualizar)
                .orElseThrow(() -> new ReglaNegocioException("Complete todos los campos"));
    }

    @Override
    @Transactional
    public void actualizarPresupuesto(ActualizarPresupuestoDTO dto, String usuario) {
        if (conceptosIncompletos(dto.getConceptos())) {
            throw new ReglaNegocioException("Complete todos los campos");
        }
        if (!montosMayoresACero(dto.getConceptos(), dto.getMontoTotal())) {
            throw new ReglaNegocioException("Los montos deben ser mayores a cero");
        }
        PresupuestoEvento presupuesto = presupuestoRepository.findById(dto.getIdPresupuesto())
                .orElseThrow(() -> new ReglaNegocioException("Complete todos los campos"));
        if (!"Pendiente".equals(presupuesto.getEstado())) {
            throw new ReglaNegocioException("El presupuesto ya está aprobado y no se puede modificar");
        }
        mapper.actualizar(dto, presupuesto);   // Actualizar presupuesto del evento
        eventos.publishEvent(new OperacionRealizadaEvent("Actualizar Presupuesto", usuario,
                "Presupuesto N.° " + presupuesto.getIdPresupuesto() + " - S/ " + presupuesto.getMontoTotal()));
    }

    /** ¿Hay campos obligatorios vacíos? Ningún concepto completo, o alguna fila a medias. */
    private boolean conceptosIncompletos(List<ConceptoPresupuestoDTO> conceptos) {
        return conceptos.stream().noneMatch(ConceptoPresupuestoDTO::estaCompleta)
                || conceptos.stream().anyMatch(c -> !c.estaVacia() && !c.estaCompleta());
    }

    /** ¿Los montos son mayores a cero? */
    private boolean montosMayoresACero(List<ConceptoPresupuestoDTO> conceptos, BigDecimal montoTotal) {
        return montoTotal.signum() > 0 && conceptos.stream().filter(ConceptoPresupuestoDTO::estaCompleta)
                .allMatch(c -> c.getMonto().signum() > 0);
    }
}
