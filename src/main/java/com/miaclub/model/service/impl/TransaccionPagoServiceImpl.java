package com.miaclub.model.service.impl;

import com.miaclub.model.dto.RegistrarTransaccionDTO;
import com.miaclub.model.entity.ComandaPedido;
import com.miaclub.model.entity.TransaccionPago;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.TransaccionPagoMapper;
import com.miaclub.model.repository.IComandaPedidoRepository;
import com.miaclub.model.repository.ITransaccionPagoRepository;
import com.miaclub.model.service.ITransaccionPagoService;
import com.miaclub.strategy.MetodoPagoStrategy;
import com.miaclub.strategy.ResultadoPago;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class TransaccionPagoServiceImpl implements ITransaccionPagoService {

    private final ITransaccionPagoRepository transaccionRepository;
    private final IComandaPedidoRepository comandaRepository;
    private final TransaccionPagoMapper mapper;
    private final ApplicationEventPublisher eventos;
    private final Map<String, MetodoPagoStrategy> metodosPago;

    public TransaccionPagoServiceImpl(ITransaccionPagoRepository transaccionRepository,
                                      IComandaPedidoRepository comandaRepository, TransaccionPagoMapper mapper,
                                      ApplicationEventPublisher eventos, List<MetodoPagoStrategy> estrategias) {
        this.transaccionRepository = transaccionRepository;
        this.comandaRepository = comandaRepository;
        this.mapper = mapper;
        this.eventos = eventos;
        this.metodosPago = estrategias.stream().collect(Collectors.toMap(MetodoPagoStrategy::tipo, Function.identity()));
    }

    @Override
    public Map<Long, String> listarComandasPendientes() {
        Map<Long, String> opciones = new LinkedHashMap<>();
        comandaRepository.findByEstadoOrderByIdComandaDesc(ComandaPedido.PENDIENTE)
                .forEach(c -> opciones.put(c.getIdComanda(), c.getDescripcion()));
        return opciones;
    }

    @Override
    public List<String> listarMetodosPago() {
        return metodosPago.keySet().stream().sorted().toList();
    }

    @Override
    @Transactional
    public TransaccionPago registrarTransaccion(RegistrarTransaccionDTO dto, String usuario) {
        MetodoPagoStrategy metodo = metodosPago.get(dto.getMetodoPago());
        ComandaPedido comanda = comandaRepository.findById(dto.getIdComanda()).orElse(null);
        if (metodo == null || comanda == null) {
            throw new ReglaNegocioException("Complete todos los campos");
        }
        if (!ComandaPedido.PENDIENTE.equals(comanda.getEstado())) {
            // [verificar] No está en este DAS; mensaje tomado de Actualizar Comanda (por ejemplo, tras un doble clic)
            throw new ReglaNegocioException("La comanda ya fue liquidada");
        }
        if (dto.getMonto().compareTo(comanda.getTotal()) < 0) {
            throw new ReglaNegocioException("El monto es insuficiente");   // ¿El monto cubre el total de la comanda? -> no
        }
        ResultadoPago resultado = metodo.procesar(comanda.getTotal());   // Enviar solicitud de autorización (Strategy)
        switch (resultado.respuesta()) {                                 // ¿Respuesta de la entidad financiera?
            case RECHAZADA -> throw new ReglaNegocioException("Operación rechazada");
            case SIN_RESPUESTA -> throw new ReglaNegocioException("No hay respuesta de la entidad financiera");
            case AUTORIZADA -> { }
        }
        // Se registra lo que se cobró (el total que autorizó la entidad), no lo entregado; la diferencia es el vuelto
        TransaccionPago transaccion = transaccionRepository.save(
                mapper.aEntidad(comanda.getIdComanda(), dto.getMetodoPago(), comanda.getTotal(), resultado));   // Registrar transacción
        comanda.setEstado(ComandaPedido.LIQUIDADA);   // [verificar] no está en el DAS: evita cobrar dos veces la comanda
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Transacción", usuario,
                comanda.getDescripcion() + " - " + resultado.detalle()));
        return transaccion;
    }
}
