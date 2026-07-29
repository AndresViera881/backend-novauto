package com.novauto.erp.vehiculo.dto;

import com.novauto.erp.vehiculo.domain.Vehiculo;
import java.math.BigDecimal;

/** Datos de salida de un vehículo. */
public record VehiculoResponse(
    Long id, String marca, String modelo, Integer anio, String version,
    String color, String placa, String vin, Integer kilometraje,
    BigDecimal precioCompra, BigDecimal precioVenta, String estado, Long sucursalId
) {
    public static VehiculoResponse de(Vehiculo v) {
        return new VehiculoResponse(
            v.getId(), v.getMarca(), v.getModelo(), v.getAnio(), v.getVersion(),
            v.getColor(), v.getPlaca(), v.getVin(), v.getKilometraje(),
            v.getPrecioCompra(), v.getPrecioVenta(), v.getEstado(), v.getSucursalId()
        );
    }
}
