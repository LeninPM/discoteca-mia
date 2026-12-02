package com.miaclub.model.mapper;

import com.miaclub.model.dto.RegistrarPadronDeInvitadosDTO;
import com.miaclub.model.entity.CampanaPromocional;
import com.miaclub.model.entity.RegistroInvitados;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class RegistroInvitadosMapper {

    /** campana puede ser null si el evento no tiene campaña (sin beneficio). */
    public RegistroInvitados aEntidad(RegistrarPadronDeInvitadosDTO dto, Long idPromotor, CampanaPromocional campana) {
        RegistroInvitados invitado = new RegistroInvitados();
        invitado.setIdEvento(dto.getIdEvento());
        invitado.setIdPromotor(idPromotor);
        invitado.setNombreCompleto(dto.getNombreCompleto().trim());
        invitado.setDni(dto.getDni().trim());
        invitado.setFechaNacimiento(dto.getFechaNacimiento());
        invitado.setFechaRegistro(LocalDateTime.now());
        invitado.setEstado("Registrado");
        if (campana != null) {
            invitado.setIdCampana(campana.getIdCampana());
            invitado.setBeneficio(campana.getDescuento() + "% de descuento - " + campana.getNombre());
        }
        return invitado;
    }
}
