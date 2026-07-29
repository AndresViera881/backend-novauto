package com.novauto.erp.shared.storage;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ArchivoRepository extends JpaRepository<Archivo, Long> {
    List<Archivo> findByEntidadTipoAndEntidadId(String entidadTipo, Long entidadId);
}
