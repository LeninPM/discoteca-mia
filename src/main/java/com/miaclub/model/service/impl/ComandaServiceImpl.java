package com.miaclub.model.service.impl;

import com.miaclub.model.dto.ActualizarComandaDTO;
import com.miaclub.model.dto.CantidadProductoDTO;
import com.miaclub.model.dto.RegistrarComandaDTO;
import com.miaclub.model.entity.ComandaPedido;
import com.miaclub.model.entity.ComprobantePago;
import com.miaclub.model.entity.ListadoProducto;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.ComandaPedidoMapper;
import com.miaclub.model.mapper.ComprobantePagoMapper;
import com.miaclub.model.mapper.TransaccionPagoMapper;
import com.miaclub.model.repository.*;
import com.miaclub.model.service.IComandaService;
import com.miaclub.strategy.MetodoPagoStrategy;
import com.miaclub.strategy.ResultadoPago;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ComandaServiceImpl implements IComandaService {

    private final IComandaPedidoRepository comandaRepository;
    private final IListadoProductoRepository productoRepository;
    private final IMesaBoxRepository mesaRepository;
    private final ITransaccionPagoRepository transaccionRepository;
    private final IComprobantePagoRepository comprobanteRepository;
    private final ComandaPedidoMapper mapper;
    private final TransaccionPagoMapper transaccionMapper;
    private final ComprobantePagoMapper comprobanteMapper;
    private final ApplicationEventPublisher eventos;
    private final Map<String, MetodoPagoStrategy> metodosPago;

    public ComandaServiceImpl(IComandaPedidoRepository comandaRepository, IListadoProductoRepository productoRepository,
                              IMesaBoxRepository mesaRepository, ITransaccionPagoRepository transaccionRepository,
                              IComprobantePagoRepository comprobanteRepository, ComandaPedidoMapper mapper,
                              TransaccionPagoMapper transaccionMapper, ComprobantePagoMapper comprobanteMapper,
                              ApplicationEventPublisher eventos, List<MetodoPagoStrategy> estrategias) {
        this.comandaRepository = comandaRepository;
        this.productoRepository = productoRepository;
        this.mesaRepository = mesaRepository;
        this.transaccionRepository = transaccionRepository;
        this.comprobanteRepository = comprobanteRepository;
        this.mapper = mapper;
        this.transaccionMapper = transaccionMapper;
        this.comprobanteMapper = comprobanteMapper;
        this.eventos = eventos;
        this.metodosPago = estrategias.stream().collect(Collectors.toMap(MetodoPagoStrategy::tipo, Function.identity()));
    }

    @Override
    public Map<Long, String> listarMesasBoxes() {
        Map<Long, String> opciones = new LinkedHashMap<>();
        mesaRepository.findAllByOrderByIdMesaBoxAsc().forEach(m -> opciones.put(m.getIdMesaBox(), m.getDescripcion()));
        return opciones;
    }

    @Override
    public List<ListadoProducto> listarCatalogo() {
        return productoRepository.findAllByOrderByNombreAsc().stream().filter(p -> p.getStockActual() > 0).toList();
    }

    @Override
    public Map<Long, ListadoProducto> productosPorId() {
        return productoRepository.findAll().stream()
                .collect(Collectors.toMap(ListadoProducto::getIdProducto, Function.identity()));
    }

    // ---------- Registrar Comanda ----------

    @Override
    public void agregarAlPedido(RegistrarComandaDTO dto, List<CantidadProductoDTO> pedido) {
        if (!productoRepository.existsById(dto.getIdProducto()) || !mesaRepository.existsById(dto.getIdMesaBox())) {
            throw new ReglaNegocioException("Complete todos los campos");
        }
        // Si el producto ya está en el pedido, se suma la cantidad
        pedido.stream().filter(l -> l.getIdProducto().equals(dto.getIdProducto())).findFirst()
                .ifPresentOrElse(l -> l.setCantidad(l.getCantidad() + dto.getCantidad()),
                        () -> pedido.add(new CantidadProductoDTO(dto.getIdProducto(), dto.getCantidad())));
    }

    @Override
    @Transactional
    public ComandaPedido registrarComanda(Long idMesaBox, List<CantidadProductoDTO> pedido, String usuario) {
        if (idMesaBox == null || pedido.isEmpty()) {
            throw new ReglaNegocioException("Complete todos los campos");
        }
        Map<Long, ListadoProducto> productos = productoRepository
                .findAllById(pedido.stream().map(CantidadProductoDTO::getIdProducto).toList()).stream()
                .collect(Collectors.toMap(ListadoProducto::getIdProducto, Function.identity()));
        if (pedido.stream().anyMatch(l -> l.getCantidad() > productos.get(l.getIdProducto()).getStockActual())) {
            throw new ReglaNegocioException("Stock insuficiente");   // ¿Hay stock suficiente? -> no
        }
        ComandaPedido comanda = comandaRepository.save(mapper.aEntidad(idMesaBox, pedido, productos));   // Calcular total y registrar
        // [verificar] El DAS no lo dice, pero sin descontar el stock la pregunta "¿Hay stock suficiente?" no sirve
        pedido.forEach(l -> {
            ListadoProducto p = productos.get(l.getIdProducto());
            p.setStockActual(p.getStockActual() - l.getCantidad());
        });
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Comanda", usuario,
                comanda.getDescripcion() + " - mesa/box N.° " + idMesaBox));
        return comanda;
    }

    // ---------- Actualizar Comanda ----------

    @Override
    public List<ComandaPedido> listarComandas() {
        return comandaRepository.findAllByOrderByIdComandaDesc();
    }

    @Override
    public List<String> listarMetodosPago() {
        return metodosPago.keySet().stream().sorted().toList();
    }

    @Override
    @Transactional
    public void actualizarComanda(ActualizarComandaDTO dto, String usuario) {
        MetodoPagoStrategy metodo = metodosPago.get(dto.getMetodoPago());
        ComandaPedido comanda = comandaRepository.findById(dto.getIdComanda()).orElse(null);
        if (metodo == null || comanda == null) {
            throw new ReglaNegocioException("Complete todos los campos");
        }
        if (!ComandaPedido.PENDIENTE.equals(comanda.getEstado())) {
            throw new ReglaNegocioException("La comanda ya fue liquidada");   // ¿La comanda está pendiente de pago? -> no
        }
        ResultadoPago resultado = metodo.procesar(comanda.getTotal());       // Registrar transacción (Strategy)
        if (!resultado.autorizado()) {
            throw new ReglaNegocioException("El pago fue rechazado");          // ¿Entidad financiera autorizó el pago? -> no
        }
        transaccionRepository.save(transaccionMapper.aEntidad(comanda.getIdComanda(), dto.getMetodoPago(),
                comanda.getTotal(), resultado));
        // Registrar comprobante de pago: [verificar] boleta sin documento; se puede volver a emitir en Registrar Comprobante
        ComprobantePago comprobante = comprobanteRepository.findByIdComanda(comanda.getIdComanda()).orElseGet(ComprobantePago::new);
        comprobanteMapper.llenar(comprobante, comanda, "Boleta", null);
        comprobante = comprobanteRepository.save(comprobante);
        comprobanteMapper.asignarSerie(comprobante);
        comanda.setEstado(ComandaPedido.LIQUIDADA);                          // Actualizar estado de comanda a "Liquidada"
        eventos.publishEvent(new OperacionRealizadaEvent("Actualizar Comanda", usuario,
                comanda.getDescripcion() + " - " + resultado.detalle() + " - " + comprobante.getSerieNumero()));
    }
}
