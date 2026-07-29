package com.novauto.erp.vehiculo.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Vehículo del catálogo. Lleva sucursal_id para el filtrado multisucursal. */
@Entity
@Table(name = "vehiculos")
public class Vehiculo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) private String marca;
    @Column(nullable = false) private String modelo;
    @Column(nullable = false) private Integer anio;
    private String version;
    private String color;
    private String placa;
    private String vin;
    private Integer kilometraje;

    @Column(name = "precio_compra", nullable = false) private BigDecimal precioCompra;
    @Column(name = "precio_venta", nullable = false)  private BigDecimal precioVenta;

    @Column(nullable = false) private String estado = "DISPONIBLE"; // DISPONIBLE, RESERVADO, VENDIDO

    @Column(name = "sucursal_id", nullable = false) private Long sucursalId;

    @Column(name = "creado_en", nullable = false) private OffsetDateTime creadoEn = OffsetDateTime.now();
    @Column(name = "actualizado_en", nullable = false) private OffsetDateTime actualizadoEn = OffsetDateTime.now();

    public Vehiculo() { }

    // Getters
    public Long getId() { return id; }
    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public Integer getAnio() { return anio; }
    public String getVersion() { return version; }
    public String getColor() { return color; }
    public String getPlaca() { return placa; }
    public String getVin() { return vin; }
    public Integer getKilometraje() { return kilometraje; }
    public BigDecimal getPrecioCompra() { return precioCompra; }
    public BigDecimal getPrecioVenta() { return precioVenta; }
    public String getEstado() { return estado; }
    public Long getSucursalId() { return sucursalId; }

    // Setters
    public void setMarca(String v) { this.marca = v; }
    public void setModelo(String v) { this.modelo = v; }
    public void setAnio(Integer v) { this.anio = v; }
    public void setVersion(String v) { this.version = v; }
    public void setColor(String v) { this.color = v; }
    public void setPlaca(String v) { this.placa = v; }
    public void setVin(String v) { this.vin = v; }
    public void setKilometraje(Integer v) { this.kilometraje = v; }
    public void setPrecioCompra(BigDecimal v) { this.precioCompra = v; }
    public void setPrecioVenta(BigDecimal v) { this.precioVenta = v; }
    public void setEstado(String v) { this.estado = v; }
    public void setSucursalId(Long v) { this.sucursalId = v; }
    public void marcarActualizado() { this.actualizadoEn = OffsetDateTime.now(); }
}
