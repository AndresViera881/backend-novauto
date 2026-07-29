package com.novauto.erp.vendedor.repository;

import com.novauto.erp.vendedor.domain.Vendedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface VendedorRepository extends JpaRepository<Vendedor, Long>,
        JpaSpecificationExecutor<Vendedor> {
    boolean existsByIdentificacion(String identificacion);
}
