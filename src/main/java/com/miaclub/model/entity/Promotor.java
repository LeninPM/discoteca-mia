package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Promotor (clase Promotor del diagrama de clases; el actor Promotor hereda de Usuario).
 * [verificar] Ningún CUS da de alta promotores: se crea al asignar el rol "Promotor" en Gestionar Usuario.
 */
@Entity
@Table(name = "tblPromotor")
@Getter
@Setter
public class Promotor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPromotor;

    /** Cuenta de acceso del promotor (tblUsuario). */
    private Long idUsuario;
    private String nombres;
    private String redSocial;
    private BigDecimal porcentajeComision;

    /** Bloqueo optimista: dos registros simultáneos en su padrón no pueden pasar los dos el cupo (ver IPromotorRepository). */
    @Version
    private long version;
}
