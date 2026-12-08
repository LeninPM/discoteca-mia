package com.miaclub.model.service.impl;

import com.miaclub.model.dto.RegistrarAbonoDTO;
import com.miaclub.model.dto.RegistrarReservaDTO;
import com.miaclub.model.entity.ComprobanteAdelanto;
import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.MesaBox;
import com.miaclub.model.entity.ReservaBox;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.ReservaBoxMapper;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IMesaBoxRepository;
import com.miaclub.model.repository.IReservaBoxRepository;
import com.miaclub.model.service.IAbonoService;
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
    private final IAbonoService abonoService;
    private final IEventoTematicoRepository eventoRepository;
    private final ReservaBoxMapper mapper;
    private final ApplicationEventPublisher eventos;

    public ReservaServiceImpl(IReservaBoxRepository reservaRepository, IMesaBoxRepository mesaRepository,
                              IAbonoService abonoService, IEventoTematicoRepository eventoRepository,
                              ReservaBoxMapper mapper, ApplicationEventPublisher eventos) {
        this.reservaRepository = reservaRepository;
        this.mesaRepository = mesaRepository;
        this.abonoService = abonoService;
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

    @Override
    public Map<Long, String> listarMesasBoxes() {
        Map<Long, String> opciones = new LinkedHashMap<>();
        mesaRepository.findAllByOrderByIdMesaBoxAsc().forEach(m -> opciones.put(m.getIdMesaBox(), m.getDescripcion()));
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
        // [verificar] no está en el DAS v6 (sí en la ECUS v5): evita reservar dos veces el mismo box o mesa para un evento
        if (reservaRepository.existsByIdEventoAndIdMesaBoxAndEstadoNot(evento.getIdEvento(), mesa.getIdMesaBox(), "Anulada")) {
            throw new ReglaNegocioException("Box o mesa no disponible");
        }
        ComprobanteAdelanto abono = registrarAbono(dto, usuario);         // <<include>> Registrar Abono
        ReservaBox nueva = mapper.aEntidad(dto);
        nueva.setIdUsuario(usuario.getIdUsuario());
        ReservaBox reserva = reservaRepository.save(nueva);                  // Registrar reserva
        abono.setIdReserva(reserva.getIdReserva());                         // el abono queda asociado a la reserva
        reserva.setIdComprobante(abono.getIdComprobante());
        mesa.setEstado("Reservada");                       // <<include>> Actualizar Estado de Mesa a "Reservada"
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Reserva", usuario.getCorreo(),
                "Reserva N.° " + reserva.getIdReserva() + " - " + mesa.getDescripcion() + " - " + evento.getNombre()));
    }

    /** ¿Abono confirmado por la entidad financiera? Usa el servicio del CUS Registrar Abono (Strategy y mínimo). */
    private ComprobanteAdelanto registrarAbono(RegistrarReservaDTO dto, Usuario usuario) {
        RegistrarAbonoDTO datos = new RegistrarAbonoDTO();
        datos.setMonto(dto.getMonto());
        datos.setMedioPago(dto.getMedioPago());
        try {
            return abonoService.registrarAbono(datos, usuario);
        } catch (ReglaNegocioException e) {
            if ("No hay respuesta de la entidad financiera".equals(e.getMessage())) {
                throw new ReglaNegocioException("No se pudo confirmar el abono");   // mensaje del DAS de Registrar Reserva
            }
            throw e;                                                    // p. ej. "El abono no alcanza el mínimo requerido"
        }
    }
}
