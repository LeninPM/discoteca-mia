package com.miaclub.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** Proveedor (clase Proveedor del diagrama de clases). [verificar] Ningún CUS registra proveedores. */
@Entity
@Table(name = "tblProveedor")
@Getter
@Setter
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProveedor;

    private String razonSocial;
    private String ruc;
    private String telefono;
    private String estado;
}
