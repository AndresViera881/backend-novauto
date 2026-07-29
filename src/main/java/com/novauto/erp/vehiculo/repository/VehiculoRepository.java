package com.novauto.erp.vehiculo.repository;

import com.novauto.erp.vehiculo.domain.Vehiculo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Repositorio de vehículos. Extiende JpaSpecificationExecutor para poder
 * aplicar el filtro multisucursal de forma componible vía Specifications.
 */
public interface VehiculoRepository extends JpaRepository<Vehiculo, Long>,
        JpaSpecificationExecutor<Vehiculo> {
    Page<Vehiculo> findBySucursalId(Long sucursalId, Pageable pageable);
    boolean existsByVin(String vin);
}
