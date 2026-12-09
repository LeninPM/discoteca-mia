package com.miaclub.model.service.impl;

import com.miaclub.model.dto.RegistrarReclamoDTO;
import com.miaclub.model.entity.OrdenCompra;
import com.miaclub.model.entity.Reclamo;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.ReclamoMapper;
import com.miaclub.model.repository.IOrdenCompraRepository;
import com.miaclub.model.repository.IProveedorRepository;
import com.miaclub.model.repository.IReclamoRepository;
import com.miaclub.model.service.IReclamoService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReclamoServiceImpl implements IReclamoService {

    private final IReclamoRepository reclamoRepository;
    private final IOrdenCompraRepository ordenRepository;
    private final IProveedorRepository proveedorRepository;
    private final ReclamoMapper mapper;
    private final ApplicationEventPublisher eventos;

    public ReclamoServiceImpl(IReclamoRepository reclamoRepository, IOrdenCompraRepository ordenRepository,
                              IProveedorRepository proveedorRepository, ReclamoMapper mapper,
                              ApplicationEventPublisher eventos) {
        this.reclamoRepository = reclamoRepository;
        this.ordenRepository = ordenRepository;
        this.proveedorRepository = proveedorRepository;
        this.mapper = mapper;
        this.eventos = eventos;
    }

    @Override
    public List<OrdenCompra> listarIngresos() {
        // [verificar] Si la recepción no cuadra, el DAS de Ingreso no registra nada: por eso se listan también las autorizadas
        return ordenRepository.findByEstadoInOrderByIdOrdenDesc(List.of(OrdenCompra.AUTORIZADA, OrdenCompra.RECIBIDA));
    }

    @Override
    public Map<Long, String> listarProveedores() {
        Map<Long, String> opciones = new LinkedHashMap<>();
        proveedorRepository.findAll().forEach(p -> opciones.put(p.getIdProveedor(), p.getRazonSocial()));
        return opciones;
    }

    @Override
    @Transactional
    public void registrarReclamo(RegistrarReclamoDTO dto, String usuario) {
        if (!Reclamo.TIPOS.contains(dto.getTipo()) || !ordenRepository.existsById(dto.getIdOrden())) {
            throw new ReglaNegocioException("Complete todos los campos");
        }
        if (reclamoRepository.existsByIdOrden(dto.getIdOrden())) {
            throw new ReglaNegocioException("Ya existe un reclamo para este producto");   // ¿Reclamo ya registrado? -> sí
        }
        Reclamo reclamo = reclamoRepository.save(mapper.aEntidad(dto));   // Registrar reclamo
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Reclamo", usuario,
                "Reclamo N.° " + reclamo.getIdReclamo() + " - orden N.° " + dto.getIdOrden() + " - " + dto.getTipo()));
    }
}
