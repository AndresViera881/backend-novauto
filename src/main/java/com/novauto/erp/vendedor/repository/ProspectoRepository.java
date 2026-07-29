package com.novauto.erp.vendedor.repository;

import com.novauto.erp.vendedor.domain.Prospecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProspectoRepository extends JpaRepository<Prospecto, Long>,
        JpaSpecificationExecutor<Prospecto> { }
