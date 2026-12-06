package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name = "tblLogAuditoria")
@Getter
@Setter
@NoArgsConstructor
public class LogAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idLog;

    private String usuario;
    private String operacion;
    private String detalle;
    private LocalDateTime fecha;

    public LogAuditoria(String usuario, String operacion, String detalle) {
        this.usuario = usuario;
        this.operacion = operacion;
        this.detalle = detalle;
        this.fecha = LocalDateTime.now(ZoneId.of("America/Lima"));
    }
}
