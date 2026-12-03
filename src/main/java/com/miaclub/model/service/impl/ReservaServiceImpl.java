package com.miaclub.model.service.impl;

import com.miaclub.model.dto.RegistrarReservaDTO;
import com.miaclub.model.entity.ComprobanteAdelanto;
import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.MesaBox;
import com.miaclub.model.entity.ReservaBox;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.ComprobanteAdelantoMapper;
import com.miaclub.model.mapper.ReservaBoxMapper;
import com.miaclub.model.repository.IComprobanteAdelantoRepository;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IMesaBoxRepository;
import com.miaclub.model.repository.IReservaBoxRepository;
import com.miaclub.model.service.IReservaService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class ReservaServiceImpl implements IReservaService {

    private final IReservaBoxRepository reservaRepository;
    private final IMesaBoxRepository mesaRepository;
    private final IComprobanteAdelantoRepository abonoRepository;
    private final IEventoTematicoRepository eventoRepository;
    private final ReservaBoxMapper mapper;
    private final ComprobanteAdelantoMapper abonoMapper;
    private final ApplicationEventPublisher eventos;

    public ReservaServiceImpl(IReservaBoxRepository reservaRepository, IMesaBoxRepository mesaRepository,
                              IComprobanteAdelantoRepository abonoRepository, IEventoTematicoRepository eventoRepository,
                              ReservaBoxMapper mapper, ComprobanteAdelantoMapper abonoMapper,
                              ApplicationEventPublisher eventos) {
        this.reservaRepository = reservaRepository;
        this.mesaRepository = mesaRepository;
        this.abonoRepository = abonoRepository;
        this.eventoRepository = eventoRepository;
        this.mapper = mapper;
        this.abonoMapper = abonoMapper;
        this.eventos = eventos;
    }

    @Override
    public Map<Long, String> listarEventos() {
        Map<Long, String> opciones = new LinkedHashMap<>();
        eventoRepository.findAllByOrderByFechaAsc().forEach(e -> opciones.put(e.getIdEvento(), e.getDescripcion()));
        return opciones;
    }

    @Override
    public Map<Long, String> listarMesasBoxes() {
        Map<Long, String> opciones = new LinkedHashMap<>();
        mesaRepository.findAllByOrderByIdMesaBoxAsc().forEach(m -> opciones.put(m.getIdMesaBox(), m.getDescripcion()));
        return opciones;
    }

    @Override
    public Map<Long, String> listarAbonosSinReserva(Usuario usuario) {
        Map<Long, String> opciones = new LinkedHashMap<>();
        (esCliente(usuario) ? abonoRepository.findByIdReservaIsNullAndIdUsuarioOrderByFechaDesc(usuario.getIdUsuario())
                : abonoRepository.findByIdReservaIsNullOrderByFechaDesc())
                .forEach(a -> opciones.put(a.getIdComprobante(), abonoMapper.aDescripcion(a)));
        return opciones;
    }

    @Override
    @Transactional
    public void registrarReserva(RegistrarReservaDTO dto, Usuario usuario) {
        EventoTematico evento = eventoRepository.findById(dto.getIdEvento())
                .orElseThrow(() -> new ReglaNegocioException("Complete los datos del cliente"));
        MesaBox mesa = mesaRepository.buscarParaReservar(dto.getIdMesaBox())   // con bloqueo optimista (evita doble reserva)
                .orElseThrow(() -> new ReglaNegocioException("Complete los datos del cliente"));
        if (dto.getNumeroPersonas() > mesa.getCapacidad()) {
            throw new ReglaNegocioException("La capacidad del box o mesa fue superada");
        }
        ComprobanteAdelanto abono = dto.getIdComprobante() == null ? null
                : abonoRepository.findById(dto.getIdComprobante()).orElse(null);
        // Un cliente solo puede usar un abono que él mismo registró
        boolean abonoAjeno = abono != null && esCliente(usuario) && !usuario.getIdUsuario().equals(abono.getIdUsuario());
        if (abono == null || abono.getIdReserva() != null || abonoAjeno) {
            throw new ReglaNegocioException("No se pudo confirmar el abono");   // ¿Abono confirmado por la entidad financiera? -> no
        }
        // [verificar] no está en el DAS v6 (sí en la ECUS v5): evita reservar dos veces el mismo box o mesa para un evento
        if (reservaRepository.existsByIdEventoAndIdMesaBoxAndEstadoNot(evento.getIdEvento(), mesa.getIdMesaBox(), "Anulada")) {
            throw new ReglaNegocioException("Box o mesa no disponible");
        }
        ReservaBox nueva = mapper.aEntidad(dto);
        nueva.setIdUsuario(usuario.getIdUsuario());
        ReservaBox reserva = reservaRepository.save(nueva);                  // Registrar reserva
        abono.setIdReserva(reserva.getIdReserva());                         // el abono queda asociado a la reserva
        mesa.setEstado("Reservada");                                         // Actualizar estado de mesa a "Reservada"
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Reserva", usuario.getCorreo(),
                "Reserva N.° " + reserva.getIdReserva() + " - " + mesa.getDescripcion() + " - " + evento.getNombre()));
    }

    private boolean esCliente(Usuario usuario) {
        return Usuario.CLIENTE.equals(usuario.getRol());
    }
}
