package com.novauto.erp.security.service;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

/**
 * Principal enriquecido de NOVAUTO. Extiende la info estándar de Spring
 * Security (username, password, authorities) con los datos necesarios para
 * el contexto multisucursal: sucursalId y flag de superusuario.
 *
 * Estos datos viajan luego al claim del JWT y se releen en cada request para
 * poblar el BranchContext.
 */
public class NovautoUserDetails implements UserDetails {

    private final Long id;
    private final String username;
    private final String passwordHash;
    private final Long sucursalId;        // null si es superusuario global
    private final boolean esSuperusuario;
    private final boolean activo;
    private final Collection<? extends GrantedAuthority> authorities;

    public NovautoUserDetails(Long id, String username, String passwordHash,
                              Long sucursalId, boolean esSuperusuario, boolean activo,
                              Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.sucursalId = sucursalId;
        this.esSuperusuario = esSuperusuario;
        this.activo = activo;
        this.authorities = authorities;
    }

    public Long getId() { return id; }
    public Long getSucursalId() { return sucursalId; }
    public boolean isEsSuperusuario() { return esSuperusuario; }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override public String getPassword() { return passwordHash; }
    @Override public String getUsername() { return username; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return activo; }
}
