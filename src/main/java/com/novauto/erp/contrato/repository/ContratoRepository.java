package com.novauto.erp.contrato.repository;

import com.novauto.erp.contrato.domain.Contrato;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ContratoRepository extends JpaRepository<Contrato, Long>,
        JpaSpecificationExecutor<Contrato> {
    long countBySucursalId(Long sucursalId);
}
