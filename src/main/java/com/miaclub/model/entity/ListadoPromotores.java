package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/** Asignación de un promotor a un evento (clase ListaPromotores del diagrama de clases, tabla tblListadoPromotores). */
@Entity
@Table(name = "tblListadoPromotores",   // "El promotor ya está asignado al evento" también en asignaciones simultáneas
        uniqueConstraints = @UniqueConstraint(name = "uk_promotor_evento", columnNames = {"idEvento", "idPromotor"}))
@Getter
@Setter
public class ListadoPromotores {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAsignacion;

    private Long idEvento;
    private Long idPromotor;
    private Long idCampana;
    private LocalDate fechaAsignacion;
}
