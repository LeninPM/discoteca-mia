package com.miaclub.model.service.impl;

import com.miaclub.model.dto.ActualizarCampanaPromocionalDTO;
import com.miaclub.model.dto.RegistrarCampanaPromocionalDTO;
import com.miaclub.model.entity.CampanaPromocional;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.CampanaPromocionalMapper;
import com.miaclub.model.mapper.EventoTematicoMapper;
import com.miaclub.model.repository.ICampanaPromocionalRepository;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.service.ICampanaService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class CampanaServiceImpl implements ICampanaService {

    private final ICampanaPromocionalRepository campanaRepository;
    private final IEventoTematicoRepository eventoRepository;
    private final CampanaPromocionalMapper mapper;
    private final EventoTematicoMapper eventoMapper;
    private final ApplicationEventPublisher eventos;

    public CampanaServiceImpl(ICampanaPromocionalRepository campanaRepository, IEventoTematicoRepository eventoRepository,
                              CampanaPromocionalMapper mapper, EventoTematicoMapper eventoMapper,
                              ApplicationEventPublisher eventos) {
        this.campanaRepository = campanaRepository;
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
    public List<CampanaPromocional> listarCampanas() {
        return campanaRepository.findAllByOrderByFechaInicioDesc();
    }

    @Override
    @Transactional
    public void registrarCampana(RegistrarCampanaPromocionalDTO dto, String usuario) {
        validarFechas(dto.getFechaInicio(), dto.getFechaFin());
        if (campanaRepository.existsByIdEventoAndNombreIgnoreCase(dto.getIdEvento(), dto.getNombre().trim())) {
            throw new ReglaNegocioException("Ya existe una campaña con ese nombre");   // ¿Campaña ya registrada para el evento? -> sí
        }
        if (!eventoRepository.existsById(dto.getIdEvento())) {
            throw new ReglaNegocioException("Complete todos los campos");
        }
        CampanaPromocional campana = campanaRepository.save(mapper.aEntidad(dto));   // Registrar campaña promocional
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Campaña Promocional", usuario,
                campana.getNombre() + " (evento N.° " + campana.getIdEvento() + ")"));
    }

    @Override
    public ActualizarCampanaPromocionalDTO buscarParaActualizar(Long idCampana) {
        return campanaRepository.findById(idCampana).map(mapper::aActualizar)
                .orElseThrow(() -> new ReglaNegocioException("Complete todos los campos"));
    }

    @Override
    @Transactional
    public void actualizarCampana(ActualizarCampanaPromocionalDTO dto, String usuario) {
        validarFechas(dto.getFechaInicio(), dto.getFechaFin());
        CampanaPromocional campana = campanaRepository.findById(dto.getIdCampana())
                .orElseThrow(() -> new ReglaNegocioException("Complete todos los campos"));
        if (campana.estaFinalizada()) {
            throw new ReglaNegocioException("La campaña ya finalizó, no se puede modificar");   // ¿Estado distinto de "Finalizada"? -> no
        }
        mapper.actualizar(dto, campana);   // Actualizar campaña promocional
        eventos.publishEvent(new OperacionRealizadaEvent("Actualizar Campaña Promocional", usuario, campana.getNombre()));
    }

    /** ¿La fecha de fin es posterior a la de inicio? */
    private void validarFechas(LocalDate inicio, LocalDate fin) {
        if (!fin.isAfter(inicio)) {
            throw new ReglaNegocioException("La fecha de fin debe ser posterior a la de inicio");
        }
    }
}
