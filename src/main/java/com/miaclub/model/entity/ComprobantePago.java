package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Boleta o factura de una comanda (clase ComprobantePago del diagrama de clases). Uno por comanda. */
@Entity
@Table(name = "tblComprobantePago")
@Getter
@Setter
public class ComprobantePago implements java.io.Serializable {   // viaja en la sesión para "Imprimir"

    public static final java.util.List<String> TIPOS = java.util.List.of("Boleta", "Factura");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idComprobante;

    @Column(unique = true)
    private Long idComanda;
    private String tipo;
    /** DNI (8 dígitos) o RUC (11 dígitos); vacío en la boleta automática de Actualizar Comanda. */
    private String documento;
    private String serieNumero;
    private BigDecimal total;
    private LocalDateTime fecha;
}
