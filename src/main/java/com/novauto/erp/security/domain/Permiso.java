package com.novauto.erp.security.domain;

import jakarta.persistence.*;

/**
 * Permiso atómico (authority). Su codigo_permiso ('VEHICULO_CREATE') es
 * exactamente la cadena que evalúa @PreAuthorize("hasAuthority('...')").
 */
@Entity
@Table(name = "permisos")
public class Permiso {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_permiso", nullable = false, unique = true)
    private String codigoPermiso;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String modulo;

    private String descripcion;

    protected Permiso() { }

    public Long getId() { return id; }
    public String getCodigoPermiso() { return codigoPermiso; }
    public String getNombre() { return nombre; }
    public String getModulo() { return modulo; }
}
