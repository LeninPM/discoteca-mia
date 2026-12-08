package com.miaclub.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/** Datos del formulario "Registrar reserva". */
@Getter
@Setter
public class RegistrarReservaDTO {

    @NotNull(message = "Complete los datos del cliente")
    private Long idEvento;

    @NotNull(message = "Complete los datos del cliente")
    private Long idMesaBox;

    @NotBlank(message = "Complete los datos del cliente")
    private String nombreCliente;

    @NotBlank(message = "Complete los datos del cliente")
    private String dniCliente;

    @NotBlank(message = "Complete los datos del cliente")
    private String celularCliente;

    @NotNull(message = "Complete los datos del cliente")
    @Positive(message = "Complete los datos del cliente")
    private Integer numeroPersonas;

    /** <<include>> Registrar Abono, en el mismo formulario: monto y medio de pago. */
    @NotNull(message = "Complete los datos del cliente")
    private java.math.BigDecimal monto;

    @NotBlank(message = "Complete los datos del cliente")
    private String medioPago;
}
