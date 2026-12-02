package com.miaclub.model.service.impl;

import com.miaclub.model.dto.RegistrarEnvioDeInformacionDelEventoDTO;
import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.ListadoPromotores;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.EventoTematicoMapper;
import com.miaclub.model.mapper.PromotorMapper;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IListadoPromotoresRepository;
import com.miaclub.model.repository.IPromotorRepository;
import com.miaclub.model.service.IEnvioInformacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class EnvioInformacionServiceImpl implements IEnvioInformacionService {

    private static final Logger log = LoggerFactory.getLogger(EnvioInformacionServiceImpl.class);
    private static final List<String> MEDIOS_ENVIO = List.of("Correo electrónico", "WhatsApp");   // [verificar]

    private final IEventoTematicoRepository eventoRepository;
    private final IListadoPromotoresRepository asignacionRepository;
    private final IPromotorRepository promotorRepository;
    private final EventoTematicoMapper eventoMapper;
    private final PromotorMapper promotorMapper;
    private final ApplicationEventPublisher eventos;

    public EnvioInformacionServiceImpl(IEventoTematicoRepository eventoRepository,
                                       IListadoPromotoresRepository asignacionRepository,
                                       IPromotorRepository promotorRepository, EventoTematicoMapper eventoMapper,
                                       PromotorMapper promotorMapper, ApplicationEventPublisher eventos) {
        this.eventoRepository = eventoRepository;
        this.asignacionRepository = asignacionRepository;
        this.promotorRepository = promotorRepository;
        this.eventoMapper = eventoMapper;
        this.promotorMapper = promotorMapper;
        this.eventos = eventos;
    }

    @Override
    public Map<Long, String> listarEventos() {
        return eventoMapper.aOpciones(eventoRepository.findAllByOrderByFechaAsc());
    }

    @Override
    public Map<Long, String> listarPromotores() {
        return promotorMapper.aOpciones(promotorRepository.findAllByOrderByNombresAsc());
    }

    @Override
    public List<String> listarMediosEnvio() {
        return MEDIOS_ENVIO;
    }

    @Override
    @Transactional
    public void registrarEnvio(RegistrarEnvioDeInformacionDelEventoDTO dto, String usuario) {
        EventoTematico evento = eventoRepository.findById(dto.getIdEvento())
                .orElseThrow(() -> new ReglaNegocioException("Complete todos los campos"));
        if (!MEDIOS_ENVIO.contains(dto.getMedioEnvio())) {
            throw new ReglaNegocioException("Complete todos los campos");
        }
        // Destinatarios: todos los asignados al evento, o solo el promotor elegido si está asignado
        List<Long> destinatarios = asignacionRepository.findByIdEvento(evento.getIdEvento()).stream()
                .map(ListadoPromotores::getIdPromotor).distinct()
                .filter(id -> RegistrarEnvioDeInformacionDelEventoDTO.TODOS.equals(dto.getPromotores())
                        || id.toString().equals(dto.getPromotores()))
                .toList();
        if (destinatarios.isEmpty()) {
            throw new ReglaNegocioException("El evento no tiene promotores asignados");
        }
        // Registrar envío y notificar a los promotores. [verificar] Notificación SIMULADA en consola;
        // el envío queda registrado en el log de auditoría (el modelo no tiene una tabla de envíos).
        log.info("[envío simulado por {}] Evento '{}' a {} promotor(es): {}", dto.getMedioEnvio(), evento.getNombre(),
                destinatarios.size(), dto.getMensaje());
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Envío de Información del Evento", usuario,
                evento.getNombre() + " - " + dto.getMedioEnvio() + " - " + destinatarios.size() + " promotor(es)"));
    }
}
