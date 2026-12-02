package com.miaclub.model.service.impl;

import com.miaclub.model.dto.ConsultarRegistroDeAccesoDTO;
import com.miaclub.model.entity.RegistroAcceso;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.EventoTematicoMapper;
import com.miaclub.model.mapper.PromotorMapper;
import com.miaclub.model.mapper.RegistroAccesoMapper;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IPromotorRepository;
import com.miaclub.model.repository.IRegistroAccesoRepository;
import com.miaclub.model.service.IRegistroAccesoService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/** Consulta: no publica OperacionRealizadaEvent. */
@Service
public class RegistroAccesoServiceImpl implements IRegistroAccesoService {

    private final IRegistroAccesoRepository accesoRepository;
    private final IEventoTematicoRepository eventoRepository;
    private final IPromotorRepository promotorRepository;
    private final RegistroAccesoMapper mapper;
    private final EventoTematicoMapper eventoMapper;
    private final PromotorMapper promotorMapper;

    public RegistroAccesoServiceImpl(IRegistroAccesoRepository accesoRepository, IEventoTematicoRepository eventoRepository,
                                     IPromotorRepository promotorRepository, RegistroAccesoMapper mapper,
                                     EventoTematicoMapper eventoMapper, PromotorMapper promotorMapper) {
        this.accesoRepository = accesoRepository;
        this.eventoRepository = eventoRepository;
        this.promotorRepository = promotorRepository;
        this.mapper = mapper;
        this.eventoMapper = eventoMapper;
        this.promotorMapper = promotorMapper;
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
    public List<RegistroAcceso> consultarIngresos(ConsultarRegistroDeAccesoDTO dto) {
        List<RegistroAcceso> ingresos = accesoRepository.buscarIngresos(dto.getIdEvento(), mapper.promotorBuscado(dto));
        if (ingresos.isEmpty()) {
            throw new ReglaNegocioException("No se encontraron registros de acceso");   // ¿La consulta devolvió registros? -> no
        }
        return ingresos;
    }
}
