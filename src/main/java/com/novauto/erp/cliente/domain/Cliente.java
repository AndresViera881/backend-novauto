package com.novauto.erp.cliente.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

/** Cliente del concesionario. Filtrado por sucursal. */
@Entity
@Table(name = "clientes")
public class Cliente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String identificacion;
    @Column(name = "tipo_identificacion", nullable = false)
    private String tipoIdentificacion = "CEDULA";
    @Column(nullable = false)
    private String nombres;
    private String apellidos;
    @Column(columnDefinition = "citext")
    private String email;
    private String telefono;
    private String direccion;
    private String ciudad;
    @Column(columnDefinition = "text")
    private String referencias;
    @Column(name = "sucursal_id", nullable = false)
    private Long sucursalId;
    @Column(name = "creado_en", nullable = false)
    private OffsetDateTime creadoEn = OffsetDateTime.now();
    @Column(name = "actualizado_en", nullable = false)
    private OffsetDateTime actualizadoEn = OffsetDateTime.now();

    public Cliente() { }

    public Long getId() { return id; }
    public String getIdentificacion() { return identificacion; }
    public String getTipoIdentificacion() { return tipoIdentificacion; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public String getDireccion() { return direccion; }
    public String getCiudad() { return ciudad; }
    public String getReferencias() { return referencias; }
    public Long getSucursalId() { return sucursalId; }

    public void setIdentificacion(String v) { this.identificacion = v; }
    public void setTipoIdentificacion(String v) { this.tipoIdentificacion = v; }
    public void setNombres(String v) { this.nombres = v; }
    public void setApellidos(String v) { this.apellidos = v; }
    public void setEmail(String v) { this.email = v; }
    public void setTelefono(String v) { this.telefono = v; }
    public void setDireccion(String v) { this.direccion = v; }
    public void setCiudad(String v) { this.ciudad = v; }
    public void setReferencias(String v) { this.referencias = v; }
    public void setSucursalId(Long v) { this.sucursalId = v; }
    public void marcarActualizado() { this.actualizadoEn = OffsetDateTime.now(); }
}
