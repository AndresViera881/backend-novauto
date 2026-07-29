package com.novauto.erp.security.repository;

import com.novauto.erp.security.domain.UsuarioPermisoDirecto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UsuarioPermisoDirectoRepository
        extends JpaRepository<UsuarioPermisoDirecto, UsuarioPermisoDirecto.Pk> {

    List<UsuarioPermisoDirecto> findByPkUsuarioId(Long usuarioId);
    void deleteByPkUsuarioIdAndPkPermisoId(Long usuarioId, Long permisoId);
}
