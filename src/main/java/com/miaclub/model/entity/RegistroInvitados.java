package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Invitado del padrón de un promotor para un evento (clase RegistroInvitados del diagrama de clases). */
@Entity
@Table(name = "tblRegistroInvitados",   // un DNI una sola vez por evento, aunque dos registros lleguen a la vez
        uniqueConstraints = @UniqueConstraint(name = "uk_invitado_evento_dni", columnNames = {"idEvento", "dni"}))
@Getter
@Setter
public class RegistroInvitados {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idInvitado;

    private Long idEvento;
    private Long idPromotor;
    private Long idCampana;
    private String nombreCompleto;
    private String dni;
    /** [verificar] No está en el DAS, pero se necesita para "¿El invitado es mayor de edad?". */
    private LocalDate fechaNacimiento;
    private LocalDateTime fechaRegistro;
    /** Descuento de la campaña del evento, si tiene. */
    private String beneficio;
    private String estado;
}
