package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Pedido de una mesa o box (clase ComandaPedido del diagrama de clases). */
@Entity
@Table(name = "tblComandaPedido")
@Getter
@Setter
public class ComandaPedido {

    public static final String PENDIENTE = "Pendiente";
    public static final String LIQUIDADA = "Liquidada";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idComanda;

    private Long idMesaBox;
    private LocalDateTime fechaHora;
    private BigDecimal total;
    private String estado;

    /** Bloqueo optimista: si la comanda se cobra dos veces a la vez (doble clic, dos cajeros), el segundo cobro falla. */
    @Version
    private long version;

    /** [verificar] La tabla de detalle no está en el modelo; guarda los productos del pedido. */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "tblDetalleComanda", joinColumns = @JoinColumn(name = "idComanda"))
    private List<LineaComanda> detalle = new ArrayList<>();

    /** Texto de los cuadros combinados "Comanda". */
    public String getDescripcion() {
        return "Comanda N.° " + idComanda + " - S/ " + total;
    }
}
