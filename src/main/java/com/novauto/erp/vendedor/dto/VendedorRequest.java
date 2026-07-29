package com.novauto.erp.vendedor.dto;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record VendedorRequest(
    @NotBlank String identificacion,
    @NotBlank String nombres,
    String apellidos,
    String email,
    String telefono,
    Long usuarioId,
    BigDecimal metaMensual,
    String estado
) { }
