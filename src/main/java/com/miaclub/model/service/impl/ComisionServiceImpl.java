package com.miaclub.model.service.impl;

import com.miaclub.model.dto.ActualizarLiquidacionDTO;
import com.miaclub.model.dto.RegistrarComisionesDTO;
import com.miaclub.model.dto.RegistrarLiquidacionDTO;
import com.miaclub.model.dto.RegistrarPagoDeComisionDTO;
import com.miaclub.model.entity.CampanaPromocional;
import com.miaclub.model.entity.LiquidacionComision;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.EventoTematicoMapper;
import com.miaclub.model.mapper.LiquidacionComisionMapper;
import com.miaclub.model.mapper.PromotorMapper;
import com.miaclub.model.repository.*;
import com.miaclub.model.service.IComisionService;
import com.miaclub.strategy.MetodoPagoStrategy;
import com.miaclub.strategy.ResultadoPago;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.miaclub.model.entity.LiquidacionComision.*;

@Service
public class ComisionServiceImpl implements IComisionService {

    private final ILiquidacionComisionRepository liquidacionRepository;
    private final IRegistroAccesoRepository accesoRepository;
    private final ICampanaPromocionalRepository campanaRepository;
    private final IEventoTematicoRepository eventoRepository;
    private final IPromotorRepository promotorRepository;
    private final LiquidacionComisionMapper mapper;
    private final EventoTematicoMapper eventoMapper;
    private final PromotorMapper promotorMapper;
    private final ApplicationEventPublisher eventos;
    private final Map<String, MetodoPagoStrategy> metodosPago;

    public ComisionServiceImpl(ILiquidacionComisionRepository liquidacionRepository, IRegistroAccesoRepository accesoRepository,
                               ICampanaPromocionalRepository campanaRepository, IEventoTematicoRepository eventoRepository,
                               IPromotorRepository promotorRepository, LiquidacionComisionMapper mapper,
                               EventoTematicoMapper eventoMapper, PromotorMapper promotorMapper,
                               ApplicationEventPublisher eventos, List<MetodoPagoStrategy> estrategias) {
        this.liquidacionRepository = liquidacionRepository;
        this.accesoRepository = accesoRepository;
        this.campanaRepository = campanaRepository;
        this.eventoRepository = eventoRepository;
        this.promotorRepository = promotorRepository;
        this.mapper = mapper;
        this.eventoMapper = eventoMapper;
        this.promotorMapper = promotorMapper;
        this.eventos = eventos;
        this.metodosPago = estrategias.stream().collect(Collectors.toMap(MetodoPagoStrategy::tipo, Function.identity()));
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
    public List<String> listarMetodosPago() {
        return metodosPago.keySet().stream().sorted().toList();
    }

    @Override
    public List<LiquidacionComision> listarLiquidaciones() {
        return liquidacionRepository.findByEstadoInOrderByIdLiquidacionDesc(List.of(PENDIENTE, PAGADA));
    }

    // ---------- Registrar Comisiones ----------

    @Override
    @Transactional
    public LiquidacionComision registrarComision(RegistrarComisionesDTO dto, String usuario) {
        long ingresos = accesoRepository.contarIngresosDelPromotor(dto.getIdEvento(), dto.getIdPromotor());   // Consultar ingresos
        if (ingresos == 0) {
            throw new ReglaNegocioException("El promotor no tiene ingresos registrados");
        }
        // [verificar] no está en el DAS: sin campaña no hay "Comisión por promotor" para calcular
        CampanaPromocional campana = campanaRepository.findFirstByIdEventoOrderByIdCampanaDesc(dto.getIdEvento())
                .orElseThrow(() -> new ReglaNegocioException("El evento no tiene una campaña con comisión por promotor"));
        // Si ya había una comisión por liquidar del promotor en el evento, se vuelve a calcular en vez de duplicarla
        LiquidacionComision comision = liquidacionRepository
                .findFirstByIdEventoAndIdPromotorAndEstado(dto.getIdEvento(), dto.getIdPromotor(), POR_LIQUIDAR)
                .orElseGet(() -> mapper.nuevaComision(dto.getIdEvento(), dto.getIdPromotor()));
        mapper.calcular(comision, ingresos, campana.getComisionPorPromotor());   // Calcular comisión según los ingresos
        liquidacionRepository.save(comision);                                     // Registrar comisión del promotor
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Comisiones", usuario,
                "Promotor N.° " + dto.getIdPromotor() + ": " + ingresos + " ingresos, S/ " + comision.getMontoComision()));
        return comision;
    }

    // ---------- Registrar Liquidación ----------

    @Override
    @Transactional
    public void registrarLiquidacion(RegistrarLiquidacionDTO dto, String usuario) {
        LiquidacionComision comision = liquidacionRepository     // Consultar comisiones pendientes del promotor
                .findFirstByIdEventoAndIdPromotorAndEstado(dto.getIdEvento(), dto.getIdPromotor(), POR_LIQUIDAR)
                .orElseThrow(() -> new ReglaNegocioException("No hay comisiones por liquidar"));
        if (liquidacionRepository.existsByIdEventoAndIdPromotorAndEstadoIn(dto.getIdEvento(), dto.getIdPromotor(),
                List.of(PENDIENTE, PAGADA))) {
            throw new ReglaNegocioException("Ya existe una liquidación para el promotor");
        }
        comision.setEstado(PENDIENTE);                 // Registrar liquidación
        comision.setFechaLiquidacion(LocalDate.now());
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Liquidación", usuario,
                "Liquidación N.° " + comision.getIdLiquidacion() + " - S/ " + comision.getMontoComision()));
    }

    // ---------- Actualizar Liquidación ----------

    @Override
    public ActualizarLiquidacionDTO buscarParaActualizar(Long idLiquidacion) {
        return liquidacionRepository.findById(idLiquidacion).map(mapper::aActualizar)
                .orElseThrow(() -> new ReglaNegocioException("Complete todos los campos"));
    }

    @Override
    @Transactional
    public void actualizarLiquidacion(ActualizarLiquidacionDTO dto, String usuario) {
        if (dto.getCantidadIngresos() <= 0 || dto.getMontoComision().signum() <= 0) {
            throw new ReglaNegocioException("Los montos deben ser mayores a cero");
        }
        LiquidacionComision liquidacion = liquidacionRepository.findById(dto.getIdLiquidacion())
                .orElseThrow(() -> new ReglaNegocioException("Complete todos los campos"));
        if (!PENDIENTE.equals(liquidacion.getEstado())) {
            throw new ReglaNegocioException("La liquidación ya fue pagada y no se modifica");
        }
        mapper.actualizar(dto, liquidacion);           // Actualizar liquidación
        eventos.publishEvent(new OperacionRealizadaEvent("Actualizar Liquidación", usuario,
                "Liquidación N.° " + liquidacion.getIdLiquidacion() + " - S/ " + liquidacion.getMontoComision()));
    }

    // ---------- Registrar Pago de Comisión ----------

    @Override
    @Transactional
    public void registrarPago(RegistrarPagoDeComisionDTO dto, String usuario) {
        MetodoPagoStrategy metodo = metodosPago.get(dto.getMetodoPago());
        LiquidacionComision liquidacion = liquidacionRepository.findById(dto.getIdLiquidacion()).orElse(null);
        if (metodo == null || liquidacion == null) {
            throw new ReglaNegocioException("Complete todos los campos");
        }
        if (!PENDIENTE.equals(liquidacion.getEstado())) {
            throw new ReglaNegocioException("La liquidación ya fue pagada");   // ¿La liquidación está pendiente? -> no
        }
        ResultadoPago resultado = metodo.procesar(liquidacion.getMontoComision());
        if (!resultado.autorizado()) {
            throw new ReglaNegocioException("No hay respuesta de la entidad financiera");   // [verificar] no está en este DAS
        }
        mapper.pagar(dto, liquidacion);   // Registrar pago de comisión y actualizar estado a "Pagada"
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Pago de Comisión", usuario,
                "Liquidación N.° " + liquidacion.getIdLiquidacion() + " - " + dto.getMetodoPago()
                        + ", operación " + liquidacion.getNumeroOperacion()));
    }
}
