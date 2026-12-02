package com.miaclub.model.service.impl;

import com.miaclub.model.dto.ConsultarLogDeAuditoriaDTO;
import com.miaclub.model.entity.LogAuditoria;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.LogAuditoriaMapper;
import com.miaclub.model.repository.ILogAuditoriaRepository;
import com.miaclub.model.repository.IUsuarioRepository;
import com.miaclub.model.service.IAuditoriaService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/** Consulta: no publica OperacionRealizadaEvent. */
@Service
public class AuditoriaServiceImpl implements IAuditoriaService {

    private final ILogAuditoriaRepository logRepository;
    private final IUsuarioRepository usuarioRepository;
    private final LogAuditoriaMapper mapper;

    public AuditoriaServiceImpl(ILogAuditoriaRepository logRepository, IUsuarioRepository usuarioRepository,
                                LogAuditoriaMapper mapper) {
        this.logRepository = logRepository;
        this.usuarioRepository = usuarioRepository;
        this.mapper = mapper;
    }

    @Override
    public List<String> listarUsuarios() {
        return usuarioRepository.findAllByOrderByCorreoAsc().stream().map(Usuario::getCorreo).toList();
    }

    @Override
    public List<LogAuditoria> consultarLog(ConsultarLogDeAuditoriaDTO dto) {
        LocalDateTime desde = mapper.desde(dto);
        LocalDateTime hasta = mapper.hasta(dto);
        List<LogAuditoria> registros = (dto.getUsuario() == null || dto.getUsuario().isBlank())
                ? logRepository.findByFechaBetweenOrderByFechaDesc(desde, hasta)
                : logRepository.findByUsuarioAndFechaBetweenOrderByFechaDesc(dto.getUsuario(), desde, hasta);
        if (registros.isEmpty()) {
            throw new ReglaNegocioException("No se encontraron registros de auditoría");   // ¿La consulta devolvió registros? -> no
        }
        return registros;
    }
}
