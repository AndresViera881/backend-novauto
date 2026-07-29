package com.novauto.erp.security.web.dto;

import java.util.List;

/**
 * Respuesta de autenticación. Incluye tokens, roles y los permisos efectivos para que
 * el frontend Angular pinte/oculte elementos sin decodificar el JWT.
 */
public record AuthResponse(
    String accessToken,
    String refreshToken,
    String username,
    String nombreCompleto,
    Long sucursalId,
    boolean global,
    List<String> permisos,
    List<String> roles
) { }
