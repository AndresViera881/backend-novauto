package com.novauto.erp.security.repository;

import com.novauto.erp.security.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    /**
     * Consulta los permisos EFECTIVOS del usuario contra la vista SQL que ya
     * resuelve (roles + GRANT) - DENY. Devuelve solo los codigo_permiso.
     * nativeQuery porque apunta a una vista, no a una entidad.
     */
    @Query(value = "SELECT codigo_permiso FROM v_usuario_permisos_efectivos WHERE usuario_id = :usuarioId",
           nativeQuery = true)
    List<String> findPermisosEfectivos(@Param("usuarioId") Long usuarioId);
}
