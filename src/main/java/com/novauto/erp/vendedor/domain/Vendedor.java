package com.novauto.erp.vendedor.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Asesor comercial vinculado a una sucursal. */
@Entity
@Table(name = "vendedores")
public class Vendedor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String identificacion;
    @Column(nullable = false) private String nombres;
    private String apellidos;
    @Column(columnDefinition = "citext") private String email;
    private String telefono;
    @Column(name = "usuario_id") private Long usuarioId;
    @Column(name = "sucursal_id", nullable = false) private Long sucursalId;
    @Column(name = "meta_mensual") private BigDecimal metaMensual = BigDecimal.ZERO;
    @Column(nullable = false) private String estado = "ACTIVO";
    @Column(name = "creado_en", nullable = false) private OffsetDateTime creadoEn = OffsetDateTime.now();

    public Vendedor() { }

    public Long getId() { return id; }
    public String getIdentificacion() { return identificacion; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public Long getUsuarioId() { return usuarioId; }
    public Long getSucursalId() { return sucursalId; }
    public BigDecimal getMetaMensual() { return metaMensual; }
    public String getEstado() { return estado; }

    public void setIdentificacion(String v){this.identificacion=v;}
    public void setNombres(String v){this.nombres=v;}
    public void setApellidos(String v){this.apellidos=v;}
    public void setEmail(String v){this.email=v;}
    public void setTelefono(String v){this.telefono=v;}
    public void setUsuarioId(Long v){this.usuarioId=v;}
    public void setSucursalId(Long v){this.sucursalId=v;}
    public void setMetaMensual(BigDecimal v){this.metaMensual=v;}
    public void setEstado(String v){this.estado=v;}
}
