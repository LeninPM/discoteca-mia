package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Box o mesa del local (clase MesaBox del diagrama de clases). */
@Entity
@Table(name = "tblMesaBox")
@Getter
@Setter
public class MesaBox {

    /** [verificar] Estados y cambios permitidos (decisión "¿Transición de estado permitida?"). */
    public static final List<String> ESTADOS = List.of("Disponible", "Reservada", "Ocupada", "Mantenimiento");
    public static final Map<String, Set<String>> TRANSICIONES = Map.of(
            "Disponible", Set.of("Reservada", "Ocupada", "Mantenimiento"),
            "Reservada", Set.of("Ocupada", "Disponible"),
            "Ocupada", Set.of("Disponible"),
            "Mantenimiento", Set.of("Disponible"));

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMesaBox;

    /** Box o Mesa. */
    private String tipo;
    private String ubicacion;
    private Integer capacidad;
    private String estado;

    /** Bloqueo optimista: dos reservas simultáneas de la misma mesa no pueden pasar las dos (ver IMesaBoxRepository). */
    @Version
    private long version;

    /** Texto del cuadro combinado "Box/Mesa". */
    public String getDescripcion() {
        return tipo + " " + idMesaBox + " - " + ubicacion + " (" + capacidad + " personas)";
    }
}
