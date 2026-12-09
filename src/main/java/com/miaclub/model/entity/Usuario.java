package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/** Cuenta de acceso al sistema (clase Usuario del diagrama de clases). Se guarda en la sesión al iniciar sesión. */
@Entity
@Table(name = "tblUsuario")
@Getter
@Setter
public class Usuario implements Serializable {

    /**
     * Rol del cliente que se registra solo (Registrar Usuario). Es el actor "Usuario" del modelo de CUS v6,
     * que la ECUS v5 pone en Registrar Reserva ("Usuario y Encargado de Reservas"). [verificar] el nombre del rol.
     */
    public static final String CLIENTE = "Usuario";

    /** Actores que heredan de Usuario en el modelo de CUS v6, más el cliente (cuadro combinado "Rol"). */
    public static final List<String> ROLES = List.of("Administrador General", "Administrador de Eventos",
            "Administrador de Sistemas", "Encargado de Almacén", "Encargado de Reservas", "Seguridad",
            "Cajero", "Bartender", "Promotor", CLIENTE);

    /** [verificar los valores] Gestionar Usuario: activar o suspender cuentas. */
    public static final List<String> ESTADOS = List.of("Activo", "Suspendido");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUsuario;

    private String nombres;
    private String apellidos;

    @Column(unique = true)
    private String dni;

    @Column(unique = true)
    private String correo;

    /** Cifrada con BCrypt. Nunca se guarda en texto plano. */
    private String contrasena;

    private String estado;

    /** Nombre del actor: Cajero, Seguridad, etc. [verificar] No está en el diagrama de clases, pero el DAS pide "menú según el rol". */
    private String rol;

    /** Recuperar Contraseña: código de verificación (cifrado con BCrypt) y hasta cuándo vale. */
    private String codigoRecuperacion;
    private LocalDateTime codigoVence;
    /** Intentos fallidos con el código actual; al llegar al máximo el código se anula. */
    private Integer intentosCodigo;

}
