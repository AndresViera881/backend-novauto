package com.novauto.erp.cliente.dto;

import jakarta.validation.constraints.NotBlank;

public record ClienteRequest(
    @NotBlank String identificacion,
    String tipoIdentificacion,
    @NotBlank String nombres,
    String apellidos,
    String email,
    String telefono,
    String direccion,
    String ciudad,
    String referencias
) { }
