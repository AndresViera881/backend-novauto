package com.novauto.erp.contrato.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/** Contrato de compra/venta de un vehículo. */
@Entity
@Table(name = "contratos")
public class Contrato {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String numero;
    @Column(name = "cliente_id", nullable = false) private Long clienteId;
    @Column(name = "vehiculo_id", nullable = false) private Long vehiculoId;
    @Column(name = "vendedor_id") private Long vendedorId;
    @Column(name = "monto_total", nullable = false) private BigDecimal montoTotal;
    @Column(nullable = false) private String estado = "BORRADOR"; // BORRADOR, FIRMADO, ANULADO, LIQUIDADO
    @Column(name = "fecha_contrato", nullable = false) private LocalDate fechaContrato = LocalDate.now();
    @Column(columnDefinition = "text") private String observaciones;
    @Column(name = "sucursal_id", nullable = false) private Long sucursalId;
    @Column(name = "creado_por") private Long creadoPor;
    @Column(name = "creado_en", nullable = false) private OffsetDateTime creadoEn = OffsetDateTime.now();
    @Column(name = "actualizado_en", nullable = false) private OffsetDateTime actualizadoEn = OffsetDateTime.now();

    public Contrato() { }

    public Long getId(){return id;}
    public String getNumero(){return numero;}
    public Long getClienteId(){return clienteId;}
    public Long getVehiculoId(){return vehiculoId;}
    public Long getVendedorId(){return vendedorId;}
    public BigDecimal getMontoTotal(){return montoTotal;}
    public String getEstado(){return estado;}
    public LocalDate getFechaContrato(){return fechaContrato;}
    public String getObservaciones(){return observaciones;}
    public Long getSucursalId(){return sucursalId;}

    public void setNumero(String v){this.numero=v;}
    public void setClienteId(Long v){this.clienteId=v;}
    public void setVehiculoId(Long v){this.vehiculoId=v;}
    public void setVendedorId(Long v){this.vendedorId=v;}
    public void setMontoTotal(BigDecimal v){this.montoTotal=v;}
    public void setEstado(String v){this.estado=v;}
    public void setObservaciones(String v){this.observaciones=v;}
    public void setSucursalId(Long v){this.sucursalId=v;}
    public void setCreadoPor(Long v){this.creadoPor=v;}
    public void marcarActualizado(){this.actualizadoEn=OffsetDateTime.now();}
}
