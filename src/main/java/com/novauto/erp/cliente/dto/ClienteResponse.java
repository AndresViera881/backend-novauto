package com.novauto.erp.cliente.dto;

import com.novauto.erp.cliente.domain.Cliente;

public record ClienteResponse(
    Long id, String identificacion, String tipoIdentificacion, String nombres,
    String apellidos, String email, String telefono, String direccion,
    String ciudad, String referencias, Long sucursalId
) {
    public static ClienteResponse de(Cliente c) {
        return new ClienteResponse(c.getId(), c.getIdentificacion(), c.getTipoIdentificacion(),
            c.getNombres(), c.getApellidos(), c.getEmail(), c.getTelefono(),
            c.getDireccion(), c.getCiudad(), c.getReferencias(), c.getSucursalId());
    }
}
