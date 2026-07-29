package com.novauto.erp.cliente.repository;

import com.novauto.erp.cliente.domain.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ClienteRepository extends JpaRepository<Cliente, Long>,
        JpaSpecificationExecutor<Cliente> {
    boolean existsByIdentificacionAndSucursalId(String identificacion, Long sucursalId);
}
