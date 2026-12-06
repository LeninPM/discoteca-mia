package com.miaclub.model.service.impl;

import com.miaclub.model.dto.ConsultarBoletoDeAccesoDTO;
import com.miaclub.model.dto.ConsultarListaDeInvitadosDTO;
import com.miaclub.model.dto.RegistrarIngresoDeAforoDTO;
import com.miaclub.model.entity.BoletoAcceso;
import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.RegistroAcceso;
import com.miaclub.model.entity.RegistroInvitados;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.BoletoAccesoMapper;
import com.miaclub.model.mapper.EventoTematicoMapper;
import com.miaclub.model.mapper.RegistroAccesoMapper;
import com.miaclub.model.repository.IBoletoAccesoRepository;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IRegistroAccesoRepository;
import com.miaclub.model.repository.IRegistroInvitadosRepository;
import com.miaclub.model.service.IControlAccesoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

@Service
public class ControlAccesoServiceImpl implements IControlAccesoService {

    private final IBoletoAccesoRepository boletoRepository;
    private final IRegistroAccesoRepository accesoRepository;
    private final IRegistroInvitadosRepository invitadoRepository;
    private final IEventoTematicoRepository eventoRepository;
    private final BoletoAccesoMapper boletoMapper;
    private final RegistroAccesoMapper accesoMapper;
    private final EventoTematicoMapper eventoMapper;
    private final ApplicationEventPublisher eventos;
    private final int aforoMaximo;

    public ControlAccesoServiceImpl(IBoletoAccesoRepository boletoRepository, IRegistroAccesoRepository accesoRepository,
                                    IRegistroInvitadosRepository invitadoRepository, IEventoTematicoRepository eventoRepository,
                                    BoletoAccesoMapper boletoMapper, RegistroAccesoMapper accesoMapper,
                                    EventoTematicoMapper eventoMapper, ApplicationEventPublisher eventos,
                                    @Value("${miaclub.aforo.maximo:300}") int aforoMaximo) {
        this.boletoRepository = boletoRepository;
        this.accesoRepository = accesoRepository;
        this.invitadoRepository = invitadoRepository;
        this.eventoRepository = eventoRepository;
        this.boletoMapper = boletoMapper;
        this.accesoMapper = accesoMapper;
        this.eventoMapper = eventoMapper;
        this.eventos = eventos;
        this.aforoMaximo = aforoMaximo;
    }

    @Override
    public Map<Long, String> listarEventos() {
        return eventoMapper.aOpciones(eventoRepository.findAllByOrderByFechaAsc());
    }

    // ---------- Consultar Boleto de Acceso (consulta: sin evento de auditoría) ----------

    @Override
    public BoletoAcceso consultarBoleto(ConsultarBoletoDeAccesoDTO dto) {
        return boletoRepository.findByCodigoQR(boletoMapper.aCodigo(dto.getCodigo()))
                .orElseThrow(() -> new ReglaNegocioException("El boleto no existe"));   // ¿La consulta devolvió el boleto? -> no
    }

    // ---------- Consultar Lista de Invitados (consulta) ----------

    @Override
    public List<RegistroInvitados> consultarInvitados(ConsultarListaDeInvitadosDTO dto) {
        List<RegistroInvitados> invitados = invitadoRepository.buscarEnLista(dto.getIdEvento(), dto.getInvitado().trim());
        if (invitados.isEmpty()) {
            throw new ReglaNegocioException("El invitado no está en la lista");
        }
        return invitados;
    }

    // ---------- Registrar Ingreso de Aforo ----------

    @Override
    @Transactional
    public RegistroAcceso registrarIngreso(RegistrarIngresoDeAforoDTO dto, String usuario) {
        // Buscar boleto de acceso: por código, o por DNI (boleto vigente del evento más próximo que no haya pasado)
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Lima"));
        String texto = dto.getBoletoODni().trim();
        BoletoAcceso boleto = boletoMapper.esDni(texto)
                ? boletoRepository.buscarVigentesPorDni(texto, hoy).stream().findFirst().orElse(null)
                : boletoRepository.findByCodigoQR(boletoMapper.aCodigo(texto)).orElse(null);
        // Evento cargado con bloqueo optimista: dos ingresos simultáneos al mismo evento no pueden superar el aforo
        EventoTematico evento = boleto == null ? null : eventoRepository.buscarParaIngreso(boleto.getIdEvento()).orElse(null);
        // ¿El boleto está vigente? Además, su evento no puede haber pasado ni estar cancelado.
        // [verificar] El grupo puede exigir que el evento sea hoy: cambiar "isBefore(hoy)" por "!isEqual(hoy)".
        if (boleto == null || !BoletoAcceso.VIGENTE.equals(boleto.getEstado()) || evento == null
                || evento.getFecha().isBefore(hoy) || "Cancelado".equals(evento.getEstado())) {
            throw new ReglaNegocioException("Boleto inválido o ya utilizado");
        }
        if (boleto.getFechaNacimientoCliente() == null
                || boleto.getFechaNacimientoCliente().plusYears(18).isAfter(hoy)) {
            throw new ReglaNegocioException("Ingreso denegado: menor de edad");        // ¿El cliente es mayor de edad? -> no
        }
        long aforoActual = accesoRepository.countByIdEvento(boleto.getIdEvento());
        if (aforoActual >= aforoMaximo) {   // [verificar] aforo máximo: miaclub.aforo.maximo
            throw new ReglaNegocioException("Se alcanzó el aforo máximo");             // ¿Hay aforo disponible? -> no
        }
        // Si el cliente está en el padrón de un promotor para ese evento, el ingreso cuenta para su comisión
        RegistroInvitados invitado = invitadoRepository
                .findFirstByIdEventoAndDni(boleto.getIdEvento(), boleto.getDniCliente()).orElse(null);
        if (invitado != null) {
            invitado.setEstado("Ingresó");
        }
        boleto.setEstado(BoletoAcceso.UTILIZADO);
        RegistroAcceso ingreso = accesoRepository.save(accesoMapper.aIngreso(boleto, invitado, aforoActual + 1));   // Registrar ingreso
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Ingreso de Aforo", usuario,
                "Boleto " + boleto.getCodigoQR() + " - DNI " + boleto.getDniCliente() + " - aforo " + ingreso.getAforoActual()));
        return ingreso;
    }
}
