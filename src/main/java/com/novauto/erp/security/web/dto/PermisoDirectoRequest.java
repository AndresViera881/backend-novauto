package com.novauto.erp.security.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Petición para asignar un permiso directo (GRANT o DENY) a un usuario.
 * Es la puerta de entrada al RBAC híbrido desde la API.
 */
public record PermisoDirectoRequest(
    @NotNull Long permisoId,
    @NotBlank String tipoConcesion  // "GRANT" o "DENY"
) { }
