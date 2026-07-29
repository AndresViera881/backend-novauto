package com.novauto.erp.vendedor.dto;

import com.novauto.erp.vendedor.domain.Vendedor;
import java.math.BigDecimal;

public record VendedorResponse(
    Long id, String identificacion, String nombres, String apellidos,
    String email, String telefono, Long usuarioId, Long sucursalId,
    BigDecimal metaMensual, String estado
) {
    public static VendedorResponse de(Vendedor v) {
        return new VendedorResponse(v.getId(), v.getIdentificacion(), v.getNombres(),
            v.getApellidos(), v.getEmail(), v.getTelefono(), v.getUsuarioId(),
            v.getSucursalId(), v.getMetaMensual(), v.getEstado());
    }
}
