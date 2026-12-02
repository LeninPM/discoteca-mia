package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Campaña promocional de un evento (clase CampañaPromocional del diagrama de clases). */
@Entity
@Table(name = "tblCampanaPromocional")
@Getter
@Setter
public class CampanaPromocional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCampana;

    private Long idEvento;
    private String nombre;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    /** Porcentaje de descuento para los invitados del padrón. */
    private BigDecimal descuento;
    /** [verificar] Monto que gana el promotor por cada invitado que ingresa. */
    private BigDecimal comisionPorPromotor;
    /** Activa o Finalizada. */
    private String estado;

    /** [verificar] Se considera finalizada si se marcó así o si ya pasó su fecha de fin. */
    public boolean estaFinalizada() {
        return "Finalizada".equals(estado) || (fechaFin != null && fechaFin.isBefore(LocalDate.now()));
    }
}
