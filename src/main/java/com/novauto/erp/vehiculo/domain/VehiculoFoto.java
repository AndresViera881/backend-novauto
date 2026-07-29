package com.novauto.erp.vehiculo.domain;

import jakarta.persistence.*;

/** Foto de la galería de un vehículo. Referencia un Archivo de Cloudinary. */
@Entity
@Table(name = "vehiculo_fotos")
public class VehiculoFoto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vehiculo_id", nullable = false) private Long vehiculoId;
    @Column(name = "archivo_id", nullable = false)  private Long archivoId;
    @Column(nullable = false) private Integer orden = 0;
    @Column(name = "es_principal", nullable = false) private boolean esPrincipal = false;

    protected VehiculoFoto() { }

    public VehiculoFoto(Long vehiculoId, Long archivoId, Integer orden, boolean esPrincipal) {
        this.vehiculoId = vehiculoId;
        this.archivoId = archivoId;
        this.orden = orden;
        this.esPrincipal = esPrincipal;
    }

    public Long getId() { return id; }
    public Long getVehiculoId() { return vehiculoId; }
    public Long getArchivoId() { return archivoId; }
    public Integer getOrden() { return orden; }
    public boolean isEsPrincipal() { return esPrincipal; }
    public void setOrden(Integer o) { this.orden = o; }
    public void setEsPrincipal(boolean p) { this.esPrincipal = p; }
}
