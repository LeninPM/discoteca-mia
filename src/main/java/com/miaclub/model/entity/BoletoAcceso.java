package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Boleto de acceso a un evento (clase BoletoAcceso del diagrama de clases).
 * [verificar] Ningún CUS crea boletos (no hay "vender entrada"): con test-run se cargan de ejemplo.
 */
@Entity
@Table(name = "tblBoletoAcceso")
@Getter
@Setter
public class BoletoAcceso {

    public static final String VIGENTE = "Vigente";
    public static final String UTILIZADO = "Utilizado";
    public static final String ANULADO = "Anulado";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idBoleto;

    /** Código del QR o del boleto impreso. */
    @Column(unique = true)
    private String codigoQR;

    private Long idEvento;
    private String tipo;
    private BigDecimal precio;
    private String estado;

    /** [verificar] Datos del cliente en el boleto; la fecha de nacimiento sirve para "¿El cliente es mayor de edad?". */
    private String dniCliente;
    private String nombreCliente;
    private LocalDate fechaNacimientoCliente;

    /** Bloqueo optimista: el mismo boleto no puede registrar dos ingresos aunque dos guardias lo escaneen a la vez. */
    @Version
    private long version;
}
