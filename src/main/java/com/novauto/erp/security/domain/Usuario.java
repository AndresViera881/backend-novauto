package com.novauto.erp.security.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Usuario del sistema.
 *
 * Las relaciones con roles se cargan LAZY: la consolidación de permisos
 * efectivos para el login NO navega este grafo, sino que usa una query
 * optimizada contra la vista v_usuario_permisos_efectivos. Estas relaciones
 * existen para el CRUD de asignación de roles/permisos.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, columnDefinition = "citext")
    private String username;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false, unique = true, columnDefinition = "citext")
    private String email;

    @Column(name = "nombre_completo", nullable = false)
    private String nombreCompleto;

    @Column(nullable = false)
    private String estado = "ACTIVO"; // ACTIVO, INACTIVO, BLOQUEADO

    /** NULL para superusuarios globales sin sucursal fija. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sucursal_id")
    private Sucursal sucursal;

    /** TRUE = ignora el filtro multisucursal (ve todas las sucursales). */
    @Column(name = "es_superusuario", nullable = false)
    private boolean esSuperusuario;

    @Column(name = "creado_en", nullable = false)
    private OffsetDateTime creadoEn = OffsetDateTime.now();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "usuario_roles",
        joinColumns = @JoinColumn(name = "usuario_id"),
        inverseJoinColumns = @JoinColumn(name = "rol_id")
    )
    private Set<Rol> roles = new HashSet<>();

    public Usuario() { }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getEmail() { return email; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getEstado() { return estado; }
    public Sucursal getSucursal() { return sucursal; }
    public boolean isEsSuperusuario() { return esSuperusuario; }
    public Set<Rol> getRoles() { return roles; }

    public boolean estaActivo() { return "ACTIVO".equals(estado); }
    public Long getSucursalId() { return sucursal != null ? sucursal.getId() : null; }

    // Setters para el CRUD de gestión de usuarios
    public void setUsername(String username) { this.username = username; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setEmail(String email) { this.email = email; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public void setEstado(String estado) { this.estado = estado; }
    public void setSucursal(Sucursal sucursal) { this.sucursal = sucursal; }
    public void setEsSuperusuario(boolean v) { this.esSuperusuario = v; }
    public void setRoles(Set<Rol> roles) { this.roles = roles; }
}
