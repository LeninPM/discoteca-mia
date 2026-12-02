package com.miaclub.model.service.impl;

import com.miaclub.model.dto.ActualizarEstadoDeMesaDTO;
import com.miaclub.model.dto.ConsultarDisponibilidadDeBoxesYMesasDTO;
import com.miaclub.model.entity.MesaBox;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.MesaBoxMapper;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IMesaBoxRepository;
import com.miaclub.model.service.IMesaBoxService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class MesaBoxServiceImpl implements IMesaBoxService {

    private final IMesaBoxRepository mesaRepository;
    private final IEventoTematicoRepository eventoRepository;
    private final MesaBoxMapper mapper;
    private final ApplicationEventPublisher eventos;

    public MesaBoxServiceImpl(IMesaBoxRepository mesaRepository, IEventoTematicoRepository eventoRepository,
                              MesaBoxMapper mapper, ApplicationEventPublisher eventos) {
        this.mesaRepository = mesaRepository;
        this.eventoRepository = eventoRepository;
        this.mapper = mapper;
        this.eventos = eventos;
    }

    @Override
    public Map<Long, String> listarEventos() {
        Map<Long, String> opciones = new LinkedHashMap<>();
        eventoRepository.findAllByOrderByFechaAsc().forEach(e -> opciones.put(e.getIdEvento(), e.getDescripcion()));
        return opciones;
    }

    /** Consulta: no publica OperacionRealizadaEvent. */
    @Override
    public List<MesaBox> consultarDisponibilidad(ConsultarDisponibilidadDeBoxesYMesasDTO dto) {
        List<MesaBox> libres = mesaRepository.buscarLibresParaEvento(dto.getIdEvento());
        if (libres.isEmpty()) {
            throw new ReglaNegocioException("No hay disponibilidad para el evento");   // ¿La consulta devolvió boxes o mesas libres? -> no
        }
        return libres;
    }

    @Override
    public List<MesaBox> listarMesasBoxes() {
        return mesaRepository.findAllByOrderByIdMesaBoxAsc();
    }

    @Override
    public ActualizarEstadoDeMesaDTO buscarParaActualizar(Long idMesaBox) {
        return mesaRepository.findById(idMesaBox).map(mapper::aActualizarEstado)
                .orElseThrow(() -> new ReglaNegocioException("Complete todos los campos"));
    }

    @Override
    @Transactional
    public void actualizarEstado(ActualizarEstadoDeMesaDTO dto, String usuario) {
        MesaBox mesa = mesaRepository.findById(dto.getIdMesaBox())
                .orElseThrow(() -> new ReglaNegocioException("Complete todos los campos"));
        String anterior = mesa.getEstado();
        if (!MesaBox.TRANSICIONES.getOrDefault(anterior, Set.of()).contains(dto.getNuevoEstado())) {
            throw new ReglaNegocioException("El cambio de estado no está permitido");   // ¿Transición de estado permitida? -> no
        }
        mesa.setEstado(dto.getNuevoEstado());   // Actualizar estado del box o mesa
        eventos.publishEvent(new OperacionRealizadaEvent("Actualizar Estado de Mesa", usuario,
                mesa.getDescripcion() + ": " + anterior + " -> " + dto.getNuevoEstado()));
    }
}
