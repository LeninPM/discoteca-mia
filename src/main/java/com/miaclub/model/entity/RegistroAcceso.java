package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Ingreso de un cliente al local (clase RegistroAcceso del diagrama de clases). Lo registra el módulo
 * Control de Acceso (Registrar Ingreso de Aforo); Campañas lo consulta para calcular comisiones.
 */
@Entity
@Table(name = "tblRegistroAcceso")
@Getter
@Setter
public class RegistroAcceso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAcceso;

    private Long idEvento;
    /** Invitado del padrón, si el cliente vino por un promotor. */
    private Long idInvitado;
    private String dni;
    private String nombreCliente;
    private LocalDateTime fechaHoraIngreso;
    private Integer aforoActual;
}
