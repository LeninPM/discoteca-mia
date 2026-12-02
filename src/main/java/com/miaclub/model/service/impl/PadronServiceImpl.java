package com.miaclub.model.service.impl;

import com.miaclub.model.dto.RegistrarPadronDeInvitadosDTO;
import com.miaclub.model.entity.CampanaPromocional;
import com.miaclub.model.entity.Promotor;
import com.miaclub.model.entity.RegistroInvitados;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.EventoTematicoMapper;
import com.miaclub.model.mapper.RegistroInvitadosMapper;
import com.miaclub.model.repository.ICampanaPromocionalRepository;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IPromotorRepository;
import com.miaclub.model.repository.IRegistroInvitadosRepository;
import com.miaclub.model.service.IPadronService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;

@Service
public class PadronServiceImpl implements IPadronService {

    private final IRegistroInvitadosRepository invitadoRepository;
    private final ICampanaPromocionalRepository campanaRepository;
    private final IPromotorRepository promotorRepository;
    private final IEventoTematicoRepository eventoRepository;
    private final RegistroInvitadosMapper mapper;
    private final EventoTematicoMapper eventoMapper;
    private final ApplicationEventPublisher eventos;
    private final int cupo;

    public PadronServiceImpl(IRegistroInvitadosRepository invitadoRepository, ICampanaPromocionalRepository campanaRepository,
                             IPromotorRepository promotorRepository, IEventoTematicoRepository eventoRepository,
                             RegistroInvitadosMapper mapper, EventoTematicoMapper eventoMapper,
                             ApplicationEventPublisher eventos,
                             @Value("${miaclub.padron.cupo-por-promotor:50}") int cupo) {
        this.invitadoRepository = invitadoRepository;
        this.campanaRepository = campanaRepository;
        this.promotorRepository = promotorRepository;
        this.eventoRepository = eventoRepository;
        this.mapper = mapper;
        this.eventoMapper = eventoMapper;
        this.eventos = eventos;
        this.cupo = cupo;
    }

    @Override
    public Map<Long, String> listarEventos() {
        return eventoMapper.aOpciones(eventoRepository.findAllByOrderByFechaAsc());
    }

    @Override
    @Transactional
    public void registrarInvitado(RegistrarPadronDeInvitadosDTO dto, Long idUsuario, String usuario) {
        Promotor promotor = promotorRepository.buscarParaPadron(idUsuario)   // con bloqueo optimista (cupo)
                .orElseThrow(() -> new ReglaNegocioException("Su usuario no está registrado como promotor"));   // [verificar]
        if (!dto.getDni().trim().matches("\\d{8}")) {
            throw new ReglaNegocioException("El DNI debe tener 8 dígitos");
        }
        if (dto.getFechaNacimiento().plusYears(18).isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("El invitado debe ser mayor de edad");
        }
        if (invitadoRepository.existsByIdEventoAndDni(dto.getIdEvento(), dto.getDni().trim())) {
            throw new ReglaNegocioException("El invitado ya está en el padrón");
        }
        // [verificar] Cupo por promotor y evento: el modelo no dice cuánto es (miaclub.padron.cupo-por-promotor)
        if (invitadoRepository.countByIdEventoAndIdPromotor(dto.getIdEvento(), promotor.getIdPromotor()) >= cupo) {
            throw new ReglaNegocioException("Superó el cupo de invitados");
        }
        if (!eventoRepository.existsById(dto.getIdEvento())) {
            throw new ReglaNegocioException("Complete todos los campos");
        }
        CampanaPromocional campana = campanaRepository.findFirstByIdEventoOrderByIdCampanaDesc(dto.getIdEvento()).orElse(null);
        RegistroInvitados invitado = invitadoRepository.save(mapper.aEntidad(dto, promotor.getIdPromotor(), campana));
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Padrón de Invitados", usuario,
                "Invitado DNI " + invitado.getDni() + " al evento N.° " + invitado.getIdEvento()));
    }
}
