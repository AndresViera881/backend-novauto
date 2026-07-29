package com.novauto.erp.shared.storage;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

/**
 * Registro de un archivo en Cloudinary, con relación polimórfica suave
 * (entidadTipo + entidadId) para servir a cualquier módulo.
 */
@Entity
@Table(name = "archivos")
public class Archivo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true)
    private String publicId;

    @Column(name = "secure_url", nullable = false)
    private String secureUrl;

    private String formato;

    @Column(name = "tipo_recurso", nullable = false)
    private String tipoRecurso = "image";

    private Long bytes;

    @Column(name = "entidad_tipo", nullable = false)
    private String entidadTipo; // CLIENTE, VEHICULO, CONTRATO

    @Column(name = "entidad_id", nullable = false)
    private Long entidadId;

    private String categoria; // CEDULA, PAPELETA, FOTO, ANEXO...

    @Column(name = "sucursal_id")
    private Long sucursalId;

    @Column(name = "subido_por")
    private Long subidoPor;

    @Column(name = "creado_en", nullable = false)
    private OffsetDateTime creadoEn = OffsetDateTime.now();

    protected Archivo() { }

    public Archivo(UploadResult r, String entidadTipo, Long entidadId, String categoria,
                   Long sucursalId, Long subidoPor) {
        this.publicId = r.publicId();
        this.secureUrl = r.secureUrl();
        this.formato = r.formato();
        this.tipoRecurso = r.tipoRecurso();
        this.bytes = r.bytes();
        this.entidadTipo = entidadTipo;
        this.entidadId = entidadId;
        this.categoria = categoria;
        this.sucursalId = sucursalId;
        this.subidoPor = subidoPor;
    }

    public Long getId() { return id; }
    public String getPublicId() { return publicId; }
    public String getSecureUrl() { return secureUrl; }
    public String getTipoRecurso() { return tipoRecurso; }
    public String getEntidadTipo() { return entidadTipo; }
    public Long getEntidadId() { return entidadId; }
    public String getCategoria() { return categoria; }
}
