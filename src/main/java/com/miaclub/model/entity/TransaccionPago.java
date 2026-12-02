package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Pago de una comanda autorizado por la entidad financiera (clase TransaccionPago del diagrama de clases). */
@Entity
@Table(name = "tblTransaccionPago")
@Getter
@Setter
public class TransaccionPago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTransaccion;

    private Long idComanda;
    private String medioPago;
    /** Monto cobrado = total de la comanda autorizado por la entidad (el vuelto no se guarda). */
    private BigDecimal monto;
    private String codigoAutorizacion;
    private String estado;
    private LocalDateTime fecha;
}
