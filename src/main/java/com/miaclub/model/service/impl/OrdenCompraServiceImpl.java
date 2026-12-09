package com.miaclub.model.service.impl;

import com.miaclub.model.dto.ActualizarOrdenDeCompraDTO;
import com.miaclub.model.dto.CantidadProductoDTO;
import com.miaclub.model.dto.ConsultarOrdenDeCompraDTO;
import com.miaclub.model.dto.RegistrarOrdenDeCompraDTO;
import com.miaclub.model.entity.ListadoProducto;
import com.miaclub.model.entity.OrdenCompra;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.ListadoProductoMapper;
import com.miaclub.model.mapper.OrdenCompraMapper;
import com.miaclub.model.repository.IListadoProductoRepository;
import com.miaclub.model.repository.IOrdenCompraRepository;
import com.miaclub.model.repository.IProveedorRepository;
import com.miaclub.model.service.IOrdenCompraService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrdenCompraServiceImpl implements IOrdenCompraService {

    private final IOrdenCompraRepository ordenRepository;
    private final IProveedorRepository proveedorRepository;
    private final IListadoProductoRepository productoRepository;
    private final OrdenCompraMapper mapper;
    private final ListadoProductoMapper productoMapper;
    private final ApplicationEventPublisher eventos;

    public OrdenCompraServiceImpl(IOrdenCompraRepository ordenRepository, IProveedorRepository proveedorRepository,
                                  IListadoProductoRepository productoRepository, OrdenCompraMapper mapper,
                                  ListadoProductoMapper productoMapper, ApplicationEventPublisher eventos) {
        this.ordenRepository = ordenRepository;
        this.proveedorRepository = proveedorRepository;
        this.productoRepository = productoRepository;
        this.mapper = mapper;
        this.productoMapper = productoMapper;
        this.eventos = eventos;
    }

    @Override
    public Map<Long, String> listarProveedores() {
        Map<Long, String> opciones = new LinkedHashMap<>();
        proveedorRepository.findAllByOrderByRazonSocialAsc().forEach(p -> opciones.put(p.getIdProveedor(), p.getRazonSocial()));
        return opciones;
    }

    @Override
    public Map<Long, ListadoProducto> productosPorId() {
        return productoRepository.findAllByOrderByNombreAsc().stream()
                .collect(Collectors.toMap(ListadoProducto::getIdProducto, Function.identity(), (a, b) -> a, LinkedHashMap::new));
    }

    @Override
    public List<CantidadProductoDTO> filasDetalle() {
        return productoMapper.aFilas(productoRepository.findAllByOrderByNombreAsc());
    }

    // ---------- Registrar Orden de Compra ----------

    @Override
    @Transactional
    public void registrarOrden(RegistrarOrdenDeCompraDTO dto, String usuario) {
        List<CantidadProductoDTO> pedidas = dto.getLineas().stream()
                .filter(l -> l.getIdProducto() != null && l.getCantidad() != null).toList();
        Map<Long, ListadoProducto> productos = productoRepository
                .findAllById(pedidas.stream().map(CantidadProductoDTO::getIdProducto).toList()).stream()
                .collect(Collectors.toMap(ListadoProducto::getIdProducto, Function.identity()));
        if (pedidas.isEmpty() || productos.size() != pedidas.size() || !proveedorRepository.existsById(dto.getIdProveedor())) {
            throw new ReglaNegocioException("Complete todos los campos");   // ¿Hay campos obligatorios vacíos? -> sí
        }
        // Consultar stock de los productos -> ¿El stock está por debajo del mínimo?
        if (productos.values().stream().anyMatch(p -> !p.bajoMinimo())) {
            throw new ReglaNegocioException("El stock aún no requiere reposición");
        }
        if (pedidas.stream().anyMatch(l -> l.getCantidad() <= 0)) {
            throw new ReglaNegocioException("Las cantidades deben ser mayores a cero");
        }
        OrdenCompra orden = ordenRepository.save(mapper.aEntidad(dto.getIdProveedor(), pedidas, productos));   // Registrar orden
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Orden de Compra", usuario,
                orden.getCodigo() + " - " + pedidas.size() + " producto(s) - S/ " + orden.getTotal()));
    }

    // ---------- Actualizar Orden de Compra ----------

    @Override
    public List<OrdenCompra> listarOrdenes() {
        return ordenRepository.findAllByOrderByIdOrdenDesc();
    }

    @Override
    @Transactional
    public void actualizarOrden(ActualizarOrdenDeCompraDTO dto, String usuario) {
        OrdenCompra orden = ordenRepository.findById(dto.getIdOrden()).orElse(null);
        if (orden == null || !List.of(OrdenCompra.AUTORIZADA, OrdenCompra.RECHAZADA).contains(dto.getEstado())) {
            throw new ReglaNegocioException("Complete todos los campos");
        }
        if (!OrdenCompra.PENDIENTE.equals(orden.getEstado())) {
            throw new ReglaNegocioException("La orden ya fue atendida");   // ¿La orden está pendiente? -> no
        }
        orden.setEstado(dto.getEstado());   // Actualizar estado de la orden de compra
        orden.setFechaAutorizacion(LocalDate.now());
        eventos.publishEvent(new OperacionRealizadaEvent("Actualizar Orden de Compra", usuario,
                orden.getCodigo() + ": " + dto.getEstado()));
    }

    // ---------- Consultar Orden de Compra (consulta) ----------

    @Override
    public List<OrdenCompra> consultarOrdenes(ConsultarOrdenDeCompraDTO dto) {
        boolean sinCodigo = dto.getCodigo() == null || dto.getCodigo().isBlank();
        boolean sinFechas = dto.getFechaInicio() == null || dto.getFechaFin() == null;
        if (sinCodigo && sinFechas) {
            throw new ReglaNegocioException("Ingrese el código y las fechas de inicio y fin");
        }
        List<OrdenCompra> ordenes;
        if (!sinCodigo) {
            Long id = mapper.aIdOrden(dto.getCodigo());
            ordenes = id == null ? List.of() : ordenRepository.findById(id).map(List::of).orElse(List.of());
        } else {
            ordenes = ordenRepository.findByFechaBetweenOrderByIdOrdenDesc(dto.getFechaInicio(), dto.getFechaFin());
        }
        if (ordenes.isEmpty()) {
            throw new ReglaNegocioException("No se encontraron órdenes de compra");
        }
        return ordenes;
    }
}
