package com.miaclub.model.service.impl;

import com.miaclub.model.dto.CantidadProductoDTO;
import com.miaclub.model.dto.ConsultarStockDTO;
import com.miaclub.model.dto.RegistrarIngresoDeProductoDTO;
import com.miaclub.model.dto.RegistrarMovimientoDeAlmacenDTO;
import com.miaclub.model.entity.LineaOrdenCompra;
import com.miaclub.model.entity.ListadoProducto;
import com.miaclub.model.entity.MovimientoAlmacen;
import com.miaclub.model.entity.OrdenCompra;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.ListadoProductoMapper;
import com.miaclub.model.mapper.MovimientoAlmacenMapper;
import com.miaclub.model.mapper.OrdenCompraMapper;
import com.miaclub.model.repository.IListadoProductoRepository;
import com.miaclub.model.repository.IMovimientoAlmacenRepository;
import com.miaclub.model.repository.IOrdenCompraRepository;
import com.miaclub.model.service.IAlmacenService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AlmacenServiceImpl implements IAlmacenService {

    private final IListadoProductoRepository productoRepository;
    private final IOrdenCompraRepository ordenRepository;
    private final IMovimientoAlmacenRepository movimientoRepository;
    private final ListadoProductoMapper productoMapper;
    private final MovimientoAlmacenMapper movimientoMapper;
    private final OrdenCompraMapper ordenMapper;
    private final ApplicationEventPublisher eventos;

    public AlmacenServiceImpl(IListadoProductoRepository productoRepository, IOrdenCompraRepository ordenRepository,
                              IMovimientoAlmacenRepository movimientoRepository, ListadoProductoMapper productoMapper,
                              MovimientoAlmacenMapper movimientoMapper, OrdenCompraMapper ordenMapper,
                              ApplicationEventPublisher eventos) {
        this.productoRepository = productoRepository;
        this.ordenRepository = ordenRepository;
        this.movimientoRepository = movimientoRepository;
        this.productoMapper = productoMapper;
        this.movimientoMapper = movimientoMapper;
        this.ordenMapper = ordenMapper;
        this.eventos = eventos;
    }

    @Override
    public List<String> listarCategorias() {
        return productoRepository.listarCategorias();
    }

    // ---------- Consultar Stock (consulta) ----------

    @Override
    public List<ListadoProducto> consultarStock(ConsultarStockDTO dto) {
        String producto = dto.getProducto() == null ? "" : dto.getProducto().trim();
        String categoria = dto.getCategoria() == null ? "" : dto.getCategoria().trim();
        if (producto.isEmpty() && categoria.isEmpty()) {
            throw new ReglaNegocioException("Ingrese un producto o categoría");
        }
        List<ListadoProducto> productos = productoRepository.buscar(producto, categoria);
        if (productos.isEmpty()) {
            throw new ReglaNegocioException("No se encontraron productos");
        }
        return productos;
    }

    @Override
    public Map<Long, String> listarProductos() {
        return productoMapper.aOpciones(productoRepository.findAllByOrderByNombreAsc());
    }

    @Override
    public Map<Long, ListadoProducto> productosPorId() {
        return productoRepository.findAll().stream()
                .collect(Collectors.toMap(ListadoProducto::getIdProducto, Function.identity()));
    }

    // ---------- Registrar Ingreso de Producto ----------

    @Override
    public Map<Long, String> listarOrdenesPorRecibir() {
        Map<Long, String> opciones = new LinkedHashMap<>();
        ordenRepository.findByEstadoInOrderByIdOrdenDesc(
                        List.of(OrdenCompra.PENDIENTE, OrdenCompra.AUTORIZADA, OrdenCompra.RECHAZADA))
                .forEach(o -> opciones.put(o.getIdOrden(), o.getCodigo() + " (" + o.getEstado() + ")"));
        return opciones;
    }

    @Override
    public OrdenCompra buscarOrden(Long idOrden) {
        return ordenRepository.findById(idOrden).orElseThrow(() -> new ReglaNegocioException("Complete todos los campos"));
    }

    @Override
    public List<CantidadProductoDTO> filasRecibido(Long idOrden) {
        return ordenMapper.aFilasRecibido(buscarOrden(idOrden));
    }

    @Override
    @Transactional
    public void registrarIngreso(RegistrarIngresoDeProductoDTO dto, String usuario) {
        if (dto.getRecibidos().isEmpty() || dto.getRecibidos().stream().anyMatch(r -> r.getCantidad() == null)) {
            throw new ReglaNegocioException("Complete todos los campos");   // ¿Hay campos obligatorios vacíos? -> sí
        }
        OrdenCompra orden = buscarOrden(dto.getIdOrden());
        if (!OrdenCompra.AUTORIZADA.equals(orden.getEstado())) {
            throw new ReglaNegocioException("La orden de compra no está autorizada");
        }
        // ¿La cantidad recibida coincide con la pedida? (en cada producto de la orden)
        Map<Long, Integer> recibido = dto.getRecibidos().stream()
                .collect(Collectors.toMap(CantidadProductoDTO::getIdProducto, CantidadProductoDTO::getCantidad, (a, b) -> a));
        for (LineaOrdenCompra linea : orden.getDetalle()) {
            if (!linea.getCantidad().equals(recibido.get(linea.getIdProducto()))) {
                throw new ReglaNegocioException("Pedido no conforme: registre un reclamo");
            }
        }
        for (LineaOrdenCompra linea : orden.getDetalle()) {
            movimientoRepository.save(movimientoMapper.aEntradaDeOrden(linea.getIdProducto(), linea.getCantidad(),
                    orden.getIdOrden()));                                                    // Registrar ingreso de producto
            ListadoProducto producto = productoRepository.findById(linea.getIdProducto()).orElseThrow();
            producto.setStockActual(producto.getStockActual() + linea.getCantidad());       // Actualizar stock del producto
        }
        orden.setEstado(OrdenCompra.RECIBIDA);
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Ingreso de Producto", usuario,
                orden.getCodigo() + " recibida (" + orden.getDetalle().size() + " producto(s))"));
    }

    // ---------- Registrar Movimiento de Almacén ----------

    @Override
    @Transactional
    public void registrarMovimiento(RegistrarMovimientoDeAlmacenDTO dto, String usuario) {
        ListadoProducto producto = productoRepository.findById(dto.getIdProducto()).orElse(null);
        if (producto == null || !List.of(MovimientoAlmacen.ENTRADA, MovimientoAlmacen.SALIDA).contains(dto.getTipo())) {
            throw new ReglaNegocioException("Complete todos los campos");
        }
        if (dto.getCantidad() <= 0) {
            throw new ReglaNegocioException("La cantidad debe ser mayor a cero");
        }
        boolean esEntrada = MovimientoAlmacen.ENTRADA.equals(dto.getTipo());
        if (!esEntrada && producto.getStockActual() < dto.getCantidad()) {
            throw new ReglaNegocioException("Stock insuficiente");   // ¿Es una entrada o hay stock suficiente? -> no
        }
        movimientoRepository.save(movimientoMapper.aEntidad(dto));   // Registrar movimiento de almacén
        producto.setStockActual(producto.getStockActual() + (esEntrada ? dto.getCantidad() : -dto.getCantidad()));
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Movimiento de Almacén", usuario,
                dto.getTipo() + " de " + dto.getCantidad() + " " + producto.getNombre() + " - " + dto.getMotivo()));
    }
}
