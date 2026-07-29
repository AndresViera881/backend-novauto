package com.novauto.erp.security.repository;

import com.novauto.erp.security.domain.Sucursal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SucursalRepository extends JpaRepository<Sucursal, Long> {
    boolean existsByCodigo(String codigo);
}
