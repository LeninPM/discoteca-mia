package com.miaclub.model.service.impl;

import com.miaclub.model.dto.ActualizarEstadoDeEventoDTO;
import com.miaclub.model.dto.RegistrarEventoTematicoDTO;
import com.miaclub.model.entity.BoletoAcceso;
import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.repository.IBoletoAccesoRepository;
import com.miaclub.model.entity.ReservaBox;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.EventoTematicoMapper;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IReservaBoxRepository;
import com.miaclub.model.service.IEventoTematicoService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class EventoTematicoServiceImpl implements IEventoTematicoService {

    private final IEventoTematicoRepository eventoRepository;
    private final IReservaBoxRepository reservaRepository;
    private final IBoletoAccesoRepository boletoRepository;
    private final EventoTematicoMapper mapper;
    private final ApplicationEventPublisher eventos;

    public EventoTematicoServiceImpl(IEventoTematicoRepository eventoRepository, IReservaBoxRepository reservaRepository,
                                     IBoletoAccesoRepository boletoRepository,
                                     EventoTematicoMapper mapper, ApplicationEventPublisher eventos) {
        this.eventoRepository = eventoRepository;
        this.reservaRepository = reservaRepository;
        this.boletoRepository = boletoRepository;
        this.mapper = mapper;
        this.eventos = eventos;
    }

    @Override
    @Transactional
    public EventoTematico registrarEvento(RegistrarEventoTematicoDTO dto, String usuario) {
        if (dto.getFecha().isBefore(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha del evento no es válida");   // ¿La fecha del evento es válida? -> no
        }
        if (eventoRepository.existsByNombreIgnoreCaseAndFecha(dto.getNombre().trim(), dto.getFecha())) {
            throw new ReglaNegocioException("Evento ya registrado");
        }
        EventoTematico evento = eventoRepository.save(mapper.aEntidad(dto));   // Registrar evento temático
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Evento Temático", usuario,
                evento.getNombre() + " - " + evento.getFecha()));
        return evento;
    }

    @Override
    public List<EventoTematico> listarEventos() {
        return eventoRepository.findAllByOrderByFechaAsc();
    }

    @Override
    public ActualizarEstadoDeEventoDTO buscarParaActualizar(Long idEvento) {
        EventoTematico evento = eventoRepository.findById(idEvento)
                .orElseThrow(() -> new ReglaNegocioException("Seleccione un evento"));
        ActualizarEstadoDeEventoDTO dto = new ActualizarEstadoDeEventoDTO();
        dto.setIdEvento(evento.getIdEvento());
        return dto;
    }

    @Override
    @Transactional
    public void actualizarEstado(ActualizarEstadoDeEventoDTO dto, String usuario) {
        EventoTematico evento = eventoRepository.findById(dto.getIdEvento())
                .orElseThrow(() -> new ReglaNegocioException("Seleccione un evento"));
        if (!EventoTematico.ESTADOS.contains(dto.getNuevoEstado())) {
            throw new ReglaNegocioException("Debe seleccionar un nuevo estado");
        }
        String anterior = evento.getEstado();
        evento.setEstado(dto.getNuevoEstado());   // Actualizar estado del evento
        String detalle = evento.getNombre() + ": " + anterior + " -> " + dto.getNuevoEstado();
        if ("Cancelado".equals(dto.getNuevoEstado())) {
            // Anular reservas y boletos si el evento se cancela
            List<ReservaBox> reservas = reservaRepository.findByIdEventoAndEstadoNot(evento.getIdEvento(), "Anulada");
            reservas.forEach(r -> r.setEstado("Anulada"));
            List<BoletoAcceso> boletos = boletoRepository.findByIdEventoAndEstado(evento.getIdEvento(), BoletoAcceso.VIGENTE);
            boletos.forEach(b -> b.setEstado(BoletoAcceso.ANULADO));
            detalle += " (" + reservas.size() + " reservas y " + boletos.size() + " boletos anulados)";
        }
        // Registrar acción en el log de auditoría
        eventos.publishEvent(new OperacionRealizadaEvent("Actualizar Estado de Evento", usuario, detalle));
    }
}
