package com.novauto.erp.shared.dto;

import com.novauto.erp.security.context.BranchContext;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications reutilizables para aplicar el filtro multisucursal a cualquier
 * entidad que tenga un atributo 'sucursalId'.
 *
 * Uso típico en un servicio:
 *   repo.findAll(BranchSpecifications.deSucursalActual(), pageable);
 *
 * Si el usuario es superusuario global (BranchContext.isGlobal()), devuelve una
 * Specification "sin filtro" (conjunction), por lo que ve todas las sucursales.
 */
public final class BranchSpecifications {

    private BranchSpecifications() { }

    public static <T> Specification<T> deSucursalActual() {
        return (root, query, cb) -> {
            if (BranchContext.isGlobal()) {
                return cb.conjunction(); // sin restricción: ve todo
            }
            Long sucursalId = BranchContext.getSucursalId();
            return cb.equal(root.get("sucursalId"), sucursalId);
        };
    }
}
