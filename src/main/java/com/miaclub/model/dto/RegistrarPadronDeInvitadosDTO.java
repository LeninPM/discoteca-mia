package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Datos del formulario "Registrar padrón de invitados". */
@Getter
@Setter
public class RegistrarPadronDeInvitadosDTO {

    @NotNull(message = "Complete todos los campos")
    private Long idEvento;

    @NotBlank(message = "Complete todos los campos")
    private String nombreCompleto;

    @NotBlank(message = "Complete todos los campos")
    private String dni;

    /** [verificar] No está en el DAS; sin ella no se puede saber si es mayor de edad. */
    @NotNull(message = "Complete todos los campos")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaNacimiento;
}
