package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Criterios del formulario de Consultar Lista de Invitados. */
@Getter
@Setter
public class ConsultarListaDeInvitadosDTO {

    @NotNull(message = "Complete todos los campos")
    private Long idEvento;

    /** DNI o nombre del invitado. */
    @NotBlank(message = "Complete todos los campos")
    private String invitado;
}
