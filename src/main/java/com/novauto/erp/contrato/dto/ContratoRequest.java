package com.novauto.erp.contrato.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ContratoRequest(
    @NotNull Long clienteId,
    @NotNull Long vehiculoId,
    Long vendedorId,
    @NotNull @DecimalMin("0.0") BigDecimal montoTotal,
    String observaciones
) { }
