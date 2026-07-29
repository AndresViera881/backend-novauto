package com.novauto.erp.security.domain;

import jakarta.persistence.*;

/**
 * Sucursal del concesionario. Vive en el paquete security porque el Usuario
 * la referencia directamente para el contexto multisucursal, pero su CRUD
 * completo está en el módulo 'sucursal'.
 */
@Entity
@Table(name = "sucursales")
public class Sucursal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false)
    private String nombre;

    private String direccion;
    private String ciudad;
    private String telefono;

    @Column(nullable = false)
    private String estado = "ACTIVA";

    protected Sucursal() { }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getEstado() { return estado; }
}
