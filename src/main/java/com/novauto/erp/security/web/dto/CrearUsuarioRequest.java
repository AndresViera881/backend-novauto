package com.novauto.erp.security.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record CrearUsuarioRequest(
    @NotBlank String username,
    @NotBlank String password,
    @NotBlank @Email String email,
    @NotBlank String nombreCompleto,
    Long sucursalId,
    boolean esSuperusuario,
    List<String> roles
) {}
