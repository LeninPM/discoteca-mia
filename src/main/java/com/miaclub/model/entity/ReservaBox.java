package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/** Reserva de un box o mesa para un evento (clase ReservaBox del diagrama de clases). */
@Entity
@Table(name = "tblReservaBox")
@Getter
@Setter
public class ReservaBox {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idReserva;

    private Long idEvento;
    private Long idMesaBox;
    /** Abono (tblComprobanteAdelanto) que confirma la reserva. */
    private Long idComprobante;

    /** [verificar] Datos del cliente guardados en la reserva; el diagrama de clases tiene una clase Cliente aparte. */
    private String nombreCliente;
    private String dniCliente;
    private String celularCliente;

    private Integer numeroPersonas;
    private LocalDateTime fechaReserva;
    private String estado;
    /** Cuenta que registró la reserva (el cliente o el Encargado de Reservas). [verificar] con el script SQL. */
    private Long idUsuario;
}
