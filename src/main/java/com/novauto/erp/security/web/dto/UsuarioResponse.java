package com.novauto.erp.security.web.dto;

import com.novauto.erp.security.domain.Usuario;
import java.util.List;

public record UsuarioResponse(
    Long id, String username, String email, String nombreCompleto,
    String estado, Long sucursalId, boolean esSuperusuario, List<String> roles
) {
    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getUsername(), u.getEmail(),
            u.getNombreCompleto(), u.getEstado(), u.getSucursalId(), u.isEsSuperusuario(),
            u.getRoles().stream().map(r -> r.getNombre()).toList());
    }
}
