package com.novauto.erp.security.repository;

import com.novauto.erp.security.domain.Permiso;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PermisoRepository extends JpaRepository<Permiso, Long> {
    Optional<Permiso> findByCodigoPermiso(String codigoPermiso);
    List<Permiso> findByModuloOrderByCodigoPermiso(String modulo);
}
