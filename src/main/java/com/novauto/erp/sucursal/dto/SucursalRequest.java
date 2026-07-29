package com.novauto.erp.sucursal.dto;

import jakarta.validation.constraints.NotBlank;

public record SucursalRequest(
    @NotBlank String codigo,
    @NotBlank String nombre,
    String direccion,
    String ciudad,
    String telefono,
    String estado
) { }
