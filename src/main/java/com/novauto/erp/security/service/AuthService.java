package com.novauto.erp.security.service;

import com.novauto.erp.security.domain.Usuario;
import com.novauto.erp.security.jwt.JwtService;
import com.novauto.erp.security.repository.UsuarioRepository;
import com.novauto.erp.security.web.dto.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Orquesta el login y la renovación de tokens.
 */
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public AuthService(AuthenticationManager authenticationManager,
                       CustomUserDetailsService userDetailsService,
                       JwtService jwtService,
                       UsuarioRepository usuarioRepository) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    /** Autentica credenciales y emite access + refresh token. */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        // Lanza excepción si las credenciales son inválidas.
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        var userDetails = (NovautoUserDetails) userDetailsService.loadUserByUsername(request.username());
        Usuario usuario = usuarioRepository.findByUsername(request.username()).orElseThrow();

        return construirRespuesta(userDetails, usuario);
    }

    /**
     * Renueva el access token a partir de un refresh válido. RECALCULA los
     * permisos (recarga desde el UserDetailsService), de modo que si cambiaron
     * los permisos del usuario, el nuevo access token ya los refleja.
     */
    @Transactional(readOnly = true)
    public AuthResponse refresh(RefreshRequest request) {
        String username = jwtService.extractUsername(request.refreshToken());
        if (username == null || !jwtService.isTokenValid(request.refreshToken(), username)) {
            throw new UsernameNotFoundException("Refresh token inválido o expirado");
        }
        var userDetails = (NovautoUserDetails) userDetailsService.loadUserByUsername(username);
        Usuario usuario = usuarioRepository.findByUsername(username).orElseThrow();
        return construirRespuesta(userDetails, usuario);
    }

    private AuthResponse construirRespuesta(NovautoUserDetails userDetails, Usuario usuario) {
        String access = jwtService.generateAccessToken(userDetails);
        String refresh = jwtService.generateRefreshToken(userDetails);
        List<String> permisos = userDetails.getAuthorities().stream()
            .map(a -> a.getAuthority()).collect(Collectors.toList());

        List<String> roles = usuario.getRoles().stream()
            .map(r -> r.getNombre())
            .collect(Collectors.toList());

        return new AuthResponse(
            access, refresh,
            usuario.getUsername(), usuario.getNombreCompleto(),
            usuario.getSucursalId(), usuario.isEsSuperusuario(),
            permisos, roles
        );
    }
}
