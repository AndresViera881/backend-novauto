package com.novauto.erp.vendedor.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

/** Lead/prospecto en el pipeline de ventas. */
@Entity
@Table(name = "prospectos")
public class Prospecto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String nombre;
    private String telefono;
    @Column(columnDefinition = "citext") private String email;
    private String origen;
    @Column(nullable = false) private String estado = "NUEVO";
    @Column(name = "vendedor_id") private Long vendedorId;
    @Column(name = "sucursal_id", nullable = false) private Long sucursalId;
    @Column(name = "cliente_id") private Long clienteId;
    @Column(name = "creado_en", nullable = false) private OffsetDateTime creadoEn = OffsetDateTime.now();
    @Column(name = "actualizado_en", nullable = false) private OffsetDateTime actualizadoEn = OffsetDateTime.now();

    protected Prospecto() { }

    public Long getId(){return id;}
    public String getNombre(){return nombre;}
    public String getTelefono(){return telefono;}
    public String getEmail(){return email;}
    public String getOrigen(){return origen;}
    public String getEstado(){return estado;}
    public Long getVendedorId(){return vendedorId;}
    public Long getSucursalId(){return sucursalId;}
    public Long getClienteId(){return clienteId;}

    public void setNombre(String v){this.nombre=v;}
    public void setTelefono(String v){this.telefono=v;}
    public void setEmail(String v){this.email=v;}
    public void setOrigen(String v){this.origen=v;}
    public void setEstado(String v){this.estado=v;}
    public void setVendedorId(Long v){this.vendedorId=v;}
    public void setSucursalId(Long v){this.sucursalId=v;}
    public void setClienteId(Long v){this.clienteId=v;}
    public void marcarActualizado(){this.actualizadoEn=OffsetDateTime.now();}
}
