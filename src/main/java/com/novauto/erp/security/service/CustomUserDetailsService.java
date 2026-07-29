package com.novauto.erp.security.service;

import com.novauto.erp.security.domain.Usuario;
import com.novauto.erp.security.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Autenticación central. Aquí ocurre el corazón del RBAC HÍBRIDO:
 * la consolidación (roles + GRANT) - DENY se delega a la vista SQL
 * v_usuario_permisos_efectivos en una sola consulta indexada, en lugar de
 * navegar el grafo JPA en memoria.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public CustomUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        // Permisos EFECTIVOS ya consolidados por la vista SQL.
        List<String> codigos = usuarioRepository.findPermisosEfectivos(usuario.getId());

        var authorities = codigos.stream()
            .map(SimpleGrantedAuthority::new)
            .collect(Collectors.toList());

        return new NovautoUserDetails(
            usuario.getId(),
            usuario.getUsername(),
            usuario.getPasswordHash(),
            usuario.getSucursalId(),
            usuario.isEsSuperusuario(),
            usuario.estaActivo(),
            authorities
        );
    }
}
