package com.novauto.erp.contrato.dto;

import com.novauto.erp.contrato.domain.Contrato;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ContratoResponse(
    Long id, String numero, Long clienteId, Long vehiculoId, Long vendedorId,
    BigDecimal montoTotal, String estado, LocalDate fechaContrato,
    String observaciones, Long sucursalId
) {
    public static ContratoResponse de(Contrato c) {
        return new ContratoResponse(c.getId(), c.getNumero(), c.getClienteId(),
            c.getVehiculoId(), c.getVendedorId(), c.getMontoTotal(), c.getEstado(),
            c.getFechaContrato(), c.getObservaciones(), c.getSucursalId());
    }
}
