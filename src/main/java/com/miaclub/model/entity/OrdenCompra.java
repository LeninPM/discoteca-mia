package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Orden de compra a un proveedor (clase OrdenCompra del diagrama de clases). */
@Entity
@Table(name = "tblOrdenCompra")
@Getter
@Setter
public class OrdenCompra {

    public static final String PENDIENTE = "Pendiente";
    public static final String AUTORIZADA = "Autorizada";
    public static final String RECHAZADA = "Rechazada";
    public static final String RECIBIDA = "Recibida";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idOrden;

    private Long idProveedor;
    private LocalDate fecha;
    private BigDecimal total;
    private String estado;
    private LocalDate fechaAutorizacion;

    /** Bloqueo optimista: la orden no se puede recibir dos veces (stock sumado doble) ni atender dos veces a la vez. */
    @Version
    private long version;

    /** [verificar] La tabla de detalle no está en el modelo; se necesita para comparar lo pedido con lo recibido. */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "tblDetalleOrdenCompra", joinColumns = @JoinColumn(name = "idOrden"))
    private List<LineaOrdenCompra> detalle = new ArrayList<>();

    /** Código que se muestra y se busca en Consultar Orden de Compra. */
    public String getCodigo() {
        return String.format("OC-%04d", idOrden);
    }
}
