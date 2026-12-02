package com.miaclub.model.mapper;

import com.miaclub.model.dto.ConsultarLogDeAuditoriaDTO;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** Convierte las fechas del formulario en el rango que se busca: desde el inicio del primer día hasta el fin del último. */
@Component
public class LogAuditoriaMapper {

    public LocalDateTime desde(ConsultarLogDeAuditoriaDTO dto) {
        return dto.getFechaInicio().atStartOfDay();
    }

    public LocalDateTime hasta(ConsultarLogDeAuditoriaDTO dto) {
        return dto.getFechaFin().plusDays(1).atStartOfDay().minusNanos(1);
    }
}
