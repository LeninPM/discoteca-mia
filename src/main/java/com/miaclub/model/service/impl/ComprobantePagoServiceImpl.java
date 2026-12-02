package com.miaclub.model.service.impl;

import com.miaclub.model.dto.RegistrarComprobanteDePagoDTO;
import com.miaclub.model.entity.ComandaPedido;
import com.miaclub.model.entity.ComprobantePago;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.ComprobantePagoMapper;
import com.miaclub.model.repository.IComandaPedidoRepository;
import com.miaclub.model.repository.IComprobantePagoRepository;
import com.miaclub.model.repository.ITransaccionPagoRepository;
import com.miaclub.model.service.IComprobantePagoService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class ComprobantePagoServiceImpl implements IComprobantePagoService {

    private final IComprobantePagoRepository comprobanteRepository;
    private final IComandaPedidoRepository comandaRepository;
    private final ITransaccionPagoRepository transaccionRepository;
    private final ComprobantePagoMapper mapper;
    private final ApplicationEventPublisher eventos;

    public ComprobantePagoServiceImpl(IComprobantePagoRepository comprobanteRepository,
                                      IComandaPedidoRepository comandaRepository,
                                      ITransaccionPagoRepository transaccionRepository, ComprobantePagoMapper mapper,
                                      ApplicationEventPublisher eventos) {
        this.comprobanteRepository = comprobanteRepository;
        this.comandaRepository = comandaRepository;
        this.transaccionRepository = transaccionRepository;
        this.mapper = mapper;
        this.eventos = eventos;
    }

    @Override
    public Map<Long, String> listarComandasLiquidadas() {
        Map<Long, String> opciones = new LinkedHashMap<>();
        comandaRepository.findByEstadoOrderByIdComandaDesc(ComandaPedido.LIQUIDADA)
                .forEach(c -> opciones.put(c.getIdComanda(), c.getDescripcion()));
        return opciones;
    }

    @Override
    @Transactional
    public ComprobantePago registrarComprobante(RegistrarComprobanteDePagoDTO dto, String usuario) {
        String documento = dto.getDocumento() == null ? "" : dto.getDocumento().trim();
        if (!documento.matches("\\d{8}|\\d{11}")) {
            throw new ReglaNegocioException("El DNI/RUC no es válido");   // ¿Documento con 8 u 11 dígitos? -> no
        }
        ComandaPedido comanda = dto.getIdComanda() == null ? null : comandaRepository.findById(dto.getIdComanda()).orElse(null);
        if (comanda == null || !transaccionRepository.existsByIdComanda(comanda.getIdComanda())) {
            throw new ReglaNegocioException("La comanda no tiene un pago registrado");
        }
        if (!ComprobantePago.TIPOS.contains(dto.getTipo())) {
            throw new ReglaNegocioException("Complete todos los campos");   // [verificar] tipo vacío: no está en el DAS
        }
        // Un comprobante por comanda: si ya había uno (la boleta automática), se vuelve a emitir con estos datos
        ComprobantePago comprobante = comprobanteRepository.findByIdComanda(comanda.getIdComanda())
                .orElseGet(ComprobantePago::new);
        mapper.llenar(comprobante, comanda, dto.getTipo(), documento);
        comprobante = comprobanteRepository.save(comprobante);                // Registrar comprobante de pago
        mapper.asignarSerie(comprobante);
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Comprobante de Pago", usuario,
                comprobante.getSerieNumero() + " - " + comanda.getDescripcion() + " - doc. " + documento));
        return comprobante;
    }
}
