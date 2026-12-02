package com.miaclub.model.service.impl;

import com.miaclub.model.dto.ConsultarListaDePromotoresDTO;
import com.miaclub.model.dto.RegistrarAsignacionDePromotoresDTO;
import com.miaclub.model.entity.Promotor;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.EventoTematicoMapper;
import com.miaclub.model.mapper.ListadoPromotoresMapper;
import com.miaclub.model.mapper.PromotorMapper;
import com.miaclub.model.repository.ICampanaPromocionalRepository;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IListadoPromotoresRepository;
import com.miaclub.model.repository.IPromotorRepository;
import com.miaclub.model.service.IPromotorService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PromotorServiceImpl implements IPromotorService {

    private final IPromotorRepository promotorRepository;
    private final IListadoPromotoresRepository asignacionRepository;
    private final IEventoTematicoRepository eventoRepository;
    private final ICampanaPromocionalRepository campanaRepository;
    private final PromotorMapper mapper;
    private final ListadoPromotoresMapper asignacionMapper;
    private final EventoTematicoMapper eventoMapper;
    private final ApplicationEventPublisher eventos;

    public PromotorServiceImpl(IPromotorRepository promotorRepository, IListadoPromotoresRepository asignacionRepository,
                               IEventoTematicoRepository eventoRepository, ICampanaPromocionalRepository campanaRepository,
                               PromotorMapper mapper, ListadoPromotoresMapper asignacionMapper,
                               EventoTematicoMapper eventoMapper, ApplicationEventPublisher eventos) {
        this.promotorRepository = promotorRepository;
        this.asignacionRepository = asignacionRepository;
        this.eventoRepository = eventoRepository;
        this.campanaRepository = campanaRepository;
        this.mapper = mapper;
        this.asignacionMapper = asignacionMapper;
        this.eventoMapper = eventoMapper;
        this.eventos = eventos;
    }

    @Override
    public Map<Long, String> listarEventos() {
        return eventoMapper.aOpciones(eventoRepository.findAllByOrderByFechaAsc());
    }

    @Override
    public Map<Long, String> listarPromotores() {
        return mapper.aOpciones(promotorRepository.findAllByOrderByNombresAsc());
    }

    @Override
    public Map<Long, String> listarCampanas() {
        Map<Long, String> opciones = new LinkedHashMap<>();
        campanaRepository.findAllByOrderByFechaInicioDesc().forEach(c -> opciones.put(c.getIdCampana(), c.getNombre()));
        return opciones;
    }

    /** Consulta: no publica OperacionRealizadaEvent. */
    @Override
    public List<Promotor> consultarLista(ConsultarListaDePromotoresDTO dto) {
        String nombre = dto.getPromotor() == null ? "" : dto.getPromotor().trim();
        List<Promotor> promotores = promotorRepository.buscarAsignadosAlEvento(dto.getIdEvento(), nombre);
        if (promotores.isEmpty()) {
            throw new ReglaNegocioException("No se encontraron promotores");   // ¿La consulta devolvió promotores? -> no
        }
        return promotores;
    }

    @Override
    @Transactional
    public void registrarAsignacion(RegistrarAsignacionDePromotoresDTO dto, String usuario) {
        if (asignacionRepository.existsByIdEventoAndIdPromotorIn(dto.getIdEvento(), dto.getIdPromotores())) {
            throw new ReglaNegocioException("El promotor ya está asignado al evento");
        }
        if (!eventoRepository.existsById(dto.getIdEvento()) || !campanaRepository.existsById(dto.getIdCampana())
                || promotorRepository.findAllById(dto.getIdPromotores()).size() != dto.getIdPromotores().size()) {
            throw new ReglaNegocioException("Complete todos los campos");   // valores que no están en las listas
        }
        asignacionRepository.saveAll(asignacionMapper.aEntidades(dto));   // Registrar asignación de promotores
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Asignación de Promotores", usuario,
                dto.getIdPromotores().size() + " promotor(es) al evento N.° " + dto.getIdEvento()));
    }
}
