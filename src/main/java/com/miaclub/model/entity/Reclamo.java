package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/** Reclamo al proveedor por una orden de compra (clase Reclamo del diagrama de clases). */
@Entity
@Table(name = "tblReclamo",   // restricción con nombre: así Hibernate también la agrega a una tabla que ya existe
        uniqueConstraints = @UniqueConstraint(name = "uk_reclamo_orden", columnNames = "idOrden"))
@Getter
@Setter
public class Reclamo {

    /** [verificar] Opciones del cuadro combinado "Tipo de reclamo". */
    public static final java.util.List<String> TIPOS =
            java.util.List.of("Cantidad incompleta", "Producto dañado", "Producto equivocado", "Otro");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idReclamo;

    /** Único (restricción uk_reclamo_orden): un solo reclamo por orden, aunque dos se registren a la vez. */
    private Long idOrden;
    private String tipo;
    @Column(length = 1000)
    private String descripcion;
    private String estado;
    private LocalDateTime fecha;
}
