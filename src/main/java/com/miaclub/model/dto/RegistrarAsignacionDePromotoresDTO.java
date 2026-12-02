package com.miaclub.model.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/** Datos del formulario "Registrar asignación de promotores". */
@Getter
@Setter
public class RegistrarAsignacionDePromotoresDTO {

    @NotNull(message = "Complete todos los campos")
    private Long idEvento;

    /** Lista de casillas "Promotores". */
    @NotEmpty(message = "Complete todos los campos")
    private List<Long> idPromotores = new ArrayList<>();

    @NotNull(message = "Complete todos los campos")
    private Long idCampana;
}
