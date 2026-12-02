package com.miaclub.model.service;

import com.miaclub.model.dto.ConsultarBoletoDeAccesoDTO;
import com.miaclub.model.dto.ConsultarListaDeInvitadosDTO;
import com.miaclub.model.dto.RegistrarIngresoDeAforoDTO;
import com.miaclub.model.entity.BoletoAcceso;
import com.miaclub.model.entity.RegistroAcceso;
import com.miaclub.model.entity.RegistroInvitados;

import java.util.List;
import java.util.Map;

/** CUS Consultar Boleto de Acceso, Consultar Lista de Invitados y Registrar Ingreso de Aforo. */
public interface IControlAccesoService {

    /** Cuadro combinado "Evento" y nombre del evento en las etiquetas: id -> texto. */
    Map<Long, String> listarEventos();

    BoletoAcceso consultarBoleto(ConsultarBoletoDeAccesoDTO dto);

    /** Grilla "Invitados". */
    List<RegistroInvitados> consultarInvitados(ConsultarListaDeInvitadosDTO dto);

    RegistroAcceso registrarIngreso(RegistrarIngresoDeAforoDTO dto, String usuario);
}
