package com.miaclub.model.service.impl;

import com.miaclub.model.dto.RegistrarAbonoDTO;
import com.miaclub.model.entity.ComprobanteAdelanto;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.ComprobanteAdelantoMapper;
import com.miaclub.model.repository.IComprobanteAdelantoRepository;
import com.miaclub.model.service.IAbonoService;
import com.miaclub.strategy.MetodoPagoStrategy;
import com.miaclub.strategy.ResultadoPago;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AbonoServiceImpl implements IAbonoService {

    private final IComprobanteAdelantoRepository abonoRepository;
    private final ComprobanteAdelantoMapper mapper;
    private final ApplicationEventPublisher eventos;
    private final Map<String, MetodoPagoStrategy> metodosPago;
    private final BigDecimal montoMinimo;

    // Inyección por constructor: Spring entrega todas las estrategias de pago que existan
    public AbonoServiceImpl(IComprobanteAdelantoRepository abonoRepository,
                            ComprobanteAdelantoMapper mapper,
                            ApplicationEventPublisher eventos,
                            List<MetodoPagoStrategy> estrategias,
                            @Value("${miaclub.abono.monto-minimo}") BigDecimal montoMinimo) {
        this.abonoRepository = abonoRepository;
        this.mapper = mapper;
        this.eventos = eventos;
        this.metodosPago = estrategias.stream()
                .collect(Collectors.toMap(MetodoPagoStrategy::tipo, Function.identity()));
        this.montoMinimo = montoMinimo;
    }

    @Override
    public List<String> listarMediosPago() {
        return metodosPago.keySet().stream().sorted().toList();
    }

    @Override
    @Transactional
    public ComprobanteAdelanto registrarAbono(RegistrarAbonoDTO dto, Usuario usuario) {
        MetodoPagoStrategy metodo = metodosPago.get(dto.getMedioPago());
        if (metodo == null) {
            throw new ReglaNegocioException("Complete todos los campos");   // medio que no está en el cuadro combinado
        }
        // ¿El abono es válido y el banco respondió?
        if (dto.getMonto().compareTo(montoMinimo) < 0) {
            throw new ReglaNegocioException("El abono no alcanza el mínimo requerido");      // monto menor al mínimo
        }
        ResultadoPago resultado = metodo.procesar(dto.getMonto());
        if (!resultado.autorizado()) {
            // [verificar] el DAS solo tiene "banco sin respuesta"; un rechazo también cae aquí
            throw new ReglaNegocioException("No hay respuesta de la entidad financiera");   // banco sin respuesta
        }
        ComprobanteAdelanto nuevo = mapper.aEntidad(dto, resultado);
        nuevo.setIdUsuario(usuario.getIdUsuario());
        ComprobanteAdelanto abono = abonoRepository.save(nuevo);   // Registrar abono
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Abono", usuario.getCorreo(),
                "Abono N.° " + abono.getIdComprobante() + " - " + resultado.detalle()));
        return abono;   // Generar constancia del abono
    }
}
