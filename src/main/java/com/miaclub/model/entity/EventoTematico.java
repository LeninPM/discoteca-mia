package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Evento temático (clase EventoTematico del diagrama de clases). Lo administra el módulo Eventos;
 * se creó antes porque Reservas lo necesita en el cuadro combinado "Evento".
 */
@Entity
@Table(name = "tblEventoTematico",   // "Evento ya registrado" también si dos registros llegan a la vez
        uniqueConstraints = @UniqueConstraint(name = "uk_evento_nombre_fecha", columnNames = {"nombre", "fecha"}))
@Getter
@Setter
public class EventoTematico {

    /** [verificar] Estados del cuadro combinado "Nuevo estado". Al registrarse queda "Programado". */
    public static final java.util.List<String> ESTADOS = java.util.List.of("Programado", "Publicado", "Finalizado", "Cancelado");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEvento;

    private String nombre;
    private String tematica;
    private LocalDate fecha;
    private BigDecimal precioEntrada;
    private String estado;

    /** Bloqueo optimista: Registrar Ingreso de Aforo sube la versión del evento para que el aforo no se supere en paralelo. */
    @Version
    private long version;

    /** Texto del cuadro combinado "Evento". */
    public String getDescripcion() {
        return nombre + " (" + fecha + ")";
    }
}
