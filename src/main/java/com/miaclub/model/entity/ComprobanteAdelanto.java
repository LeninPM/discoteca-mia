package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Abono (adelanto). Se registra primero y queda asociado a la reserva al registrar la reserva. */
@Entity
@Table(name = "tblComprobanteAdelanto")
@Getter
@Setter
public class ComprobanteAdelanto implements java.io.Serializable {   // viaja en la sesión como constancia

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idComprobante;

    /** Vacío hasta que el abono se usa en Registrar Reserva. */
    private Long idReserva;
    private BigDecimal monto;
    private String medioPago;
    /** Lo devuelve la entidad financiera (vacío en efectivo). */
    private String numeroOperacion;
    private LocalDateTime fecha;
    /** Cuenta que registró el abono: un cliente solo puede usar sus propios abonos en Registrar Reserva. */
    private Long idUsuario;

    /** Bloqueo optimista: el mismo abono no puede quedar enlazado a dos reservas hechas al mismo tiempo. */
    @Version
    private long version;
}
