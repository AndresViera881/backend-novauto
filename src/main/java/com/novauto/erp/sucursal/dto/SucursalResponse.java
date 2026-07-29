package com.novauto.erp.sucursal.dto;

import com.novauto.erp.security.domain.Sucursal;

public record SucursalResponse(
    Long id, String codigo, String nombre, String estado
) {
    public static SucursalResponse de(Sucursal s) {
        return new SucursalResponse(s.getId(), s.getCodigo(), s.getNombre(), s.getEstado());
    }
}
