package com.novauto.erp.security.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Permiso directo asignado a un usuario (parte "híbrida" del RBAC).
 * tipo_concesion = GRANT (suma) o DENY (resta, prevalece sobre todo).
 */
@Entity
@Table(name = "usuario_permisos_directos")
public class UsuarioPermisoDirecto {

    @EmbeddedId
    private Pk pk;

    @Column(name = "tipo_concesion", nullable = false)
    private String tipoConcesion; // GRANT | DENY

    @Column(name = "asignado_por")
    private Long asignadoPor;

    @Column(name = "asignado_en", nullable = false)
    private OffsetDateTime asignadoEn = OffsetDateTime.now();

    protected UsuarioPermisoDirecto() { }

    public UsuarioPermisoDirecto(Long usuarioId, Long permisoId, String tipoConcesion, Long asignadoPor) {
        this.pk = new Pk(usuarioId, permisoId);
        this.tipoConcesion = tipoConcesion;
        this.asignadoPor = asignadoPor;
    }

    public Pk getPk() { return pk; }
    public String getTipoConcesion() { return tipoConcesion; }
    public void setTipoConcesion(String t) { this.tipoConcesion = t; }

    /** Clave primaria compuesta (usuario_id, permiso_id). */
    @Embeddable
    public static class Pk implements Serializable {
        @Column(name = "usuario_id")
        private Long usuarioId;
        @Column(name = "permiso_id")
        private Long permisoId;

        protected Pk() { }
        public Pk(Long usuarioId, Long permisoId) {
            this.usuarioId = usuarioId;
            this.permisoId = permisoId;
        }
        public Long getUsuarioId() { return usuarioId; }
        public Long getPermisoId() { return permisoId; }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Pk pk)) return false;
            return Objects.equals(usuarioId, pk.usuarioId) && Objects.equals(permisoId, pk.permisoId);
        }
        @Override public int hashCode() { return Objects.hash(usuarioId, permisoId); }
    }
}
