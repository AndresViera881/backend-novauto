package com.novauto.erp.vehiculo.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/** Datos de entrada para crear/editar un vehículo. */
public record VehiculoRequest(
    @NotBlank String marca,
    @NotBlank String modelo,
    @NotNull @Min(1950) @Max(2100) Integer anio,
    String version,
    String color,
    String placa,
    String vin,
    @Min(0) Integer kilometraje,
    @NotNull @DecimalMin("0.0") BigDecimal precioCompra,
    @NotNull @DecimalMin("0.0") BigDecimal precioVenta,
    String estado
) { }
