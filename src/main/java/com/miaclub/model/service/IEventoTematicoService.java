package com.miaclub.model.service;

import com.miaclub.model.dto.ActualizarEstadoDeEventoDTO;
import com.miaclub.model.dto.RegistrarEventoTematicoDTO;
import com.miaclub.model.entity.EventoTematico;

import java.util.List;

public interface IEventoTematicoService {

    /** Devuelve el evento registrado, para seguir con Registrar Envío de Información del Evento. */
    EventoTematico registrarEvento(RegistrarEventoTematicoDTO dto, String usuario);

    /** Grilla "Eventos". */
    List<EventoTematico> listarEventos();

    ActualizarEstadoDeEventoDTO buscarParaActualizar(Long idEvento);

    void actualizarEstado(ActualizarEstadoDeEventoDTO dto, String usuario);
}
