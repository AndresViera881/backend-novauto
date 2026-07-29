package com.novauto.erp.vehiculo.repository;

import com.novauto.erp.vehiculo.domain.VehiculoFoto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface VehiculoFotoRepository extends JpaRepository<VehiculoFoto, Long> {
    List<VehiculoFoto> findByVehiculoIdOrderByOrden(Long vehiculoId);

    /** Quita la marca de principal de todas las fotos del vehículo (para reasignar). */
    @Modifying
    @Query("UPDATE VehiculoFoto f SET f.esPrincipal = false WHERE f.vehiculoId = :vehiculoId")
    void limpiarPrincipal(@Param("vehiculoId") Long vehiculoId);
}
