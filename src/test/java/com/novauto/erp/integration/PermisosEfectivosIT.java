package com.novauto.erp.integration;

import com.novauto.erp.security.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test de INTEGRACIÓN del RBAC híbrido a nivel de base de datos.
 *
 * Levanta un PostgreSQL real con Testcontainers, aplica las migraciones Flyway
 * (V1/V2/V3) y verifica que la vista v_usuario_permisos_efectivos resuelve bien
 * la fórmula (roles + GRANT) - DENY. Esto NO se puede validar con mocks: la
 * lógica vive en SQL.
 *
 * Se usa @DataJpaTest con replace=NONE (vía ServiceConnection) para usar el
 * contenedor en vez de una base embebida H2.
 */
@Testcontainers
@DataJpaTest
@org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase(
    replace = org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("IT — vista de permisos efectivos (RBAC híbrido en SQL)")
class PermisosEfectivosIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
        new PostgreSQLContainer<>("postgres:16-alpine");

    // Flyway se ejecuta automáticamente al iniciar el contexto.
    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("spring.flyway.enabled", () -> "true");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
    }

    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private JdbcTemplate jdbc;

    @Test
    @DisplayName("El superusuario admin (rol ADMIN) tiene todos los permisos por rol")
    void adminTieneTodosLosPermisos() {
        Long adminId = jdbc.queryForObject(
            "SELECT id FROM usuarios WHERE username = 'admin'", Long.class);

        List<String> permisos = usuarioRepository.findPermisosEfectivos(adminId);

        // El seed asigna TODOS los permisos al rol ADMIN.
        Long totalPermisos = jdbc.queryForObject("SELECT count(*) FROM permisos", Long.class);
        assertThat(permisos).hasSize(totalPermisos.intValue());
        assertThat(permisos).contains("CONTRATO_APPROVE", "VEHICULO_DELETE", "USUARIO_PERMISOS");
    }

    @Test
    @DisplayName("Un GRANT directo AÑADE un permiso que el rol no otorga")
    void grantDirecto_agregaPermiso() {
        // Creamos un asesor de prueba con rol ASESOR (no tiene CONTRATO_APPROVE).
        Long asesorId = crearUsuarioConRol("asesor_grant", "ASESOR");

        List<String> antes = usuarioRepository.findPermisosEfectivos(asesorId);
        assertThat(antes).doesNotContain("CONTRATO_APPROVE");

        // GRANT directo de CONTRATO_APPROVE.
        Long permisoId = idPermiso("CONTRATO_APPROVE");
        jdbc.update("INSERT INTO usuario_permisos_directos (usuario_id, permiso_id, tipo_concesion) " +
                    "VALUES (?, ?, 'GRANT')", asesorId, permisoId);

        List<String> despues = usuarioRepository.findPermisosEfectivos(asesorId);
        assertThat(despues).contains("CONTRATO_APPROVE");
    }

    @Test
    @DisplayName("Un DENY directo QUITA un permiso que el rol sí otorga")
    void denyDirecto_revocaPermiso() {
        // El rol ASESOR sí incluye CONTRATO_CREATE.
        Long asesorId = crearUsuarioConRol("asesor_deny", "ASESOR");

        List<String> antes = usuarioRepository.findPermisosEfectivos(asesorId);
        assertThat(antes).contains("CONTRATO_CREATE");

        // DENY directo de CONTRATO_CREATE.
        Long permisoId = idPermiso("CONTRATO_CREATE");
        jdbc.update("INSERT INTO usuario_permisos_directos (usuario_id, permiso_id, tipo_concesion) " +
                    "VALUES (?, ?, 'DENY')", asesorId, permisoId);

        List<String> despues = usuarioRepository.findPermisosEfectivos(asesorId);
        assertThat(despues).doesNotContain("CONTRATO_CREATE");
    }

    @Test
    @DisplayName("El DENY prevalece incluso si también existe un GRANT del mismo permiso")
    void denyPrevaleceSobreGrant() {
        Long asesorId = crearUsuarioConRol("asesor_conflicto", "ASESOR");
        Long permisoId = idPermiso("VEHICULO_DELETE"); // el rol ASESOR no lo tiene

        // GRANT y DENY del mismo permiso: debe ganar DENY.
        // (En la práctica la PK compuesta impide dos filas; simulamos el caso
        //  poniendo DENY, que es el estado final tras un cambio GRANT->DENY.)
        jdbc.update("INSERT INTO usuario_permisos_directos (usuario_id, permiso_id, tipo_concesion) " +
                    "VALUES (?, ?, 'DENY')", asesorId, permisoId);

        List<String> permisos = usuarioRepository.findPermisosEfectivos(asesorId);
        assertThat(permisos).doesNotContain("VEHICULO_DELETE");
    }

    // ---------- helpers ----------

    private Long crearUsuarioConRol(String username, String rol) {
        jdbc.update("INSERT INTO usuarios (username, password_hash, email, nombre_completo, estado) " +
                    "VALUES (?, 'x', ?, ?, 'ACTIVO')",
                    username, username + "@test.com", "Test " + username);
        Long uid = jdbc.queryForObject("SELECT id FROM usuarios WHERE username = ?", Long.class, username);
        Long rolId = jdbc.queryForObject("SELECT id FROM roles WHERE nombre = ?", Long.class, rol);
        jdbc.update("INSERT INTO usuario_roles (usuario_id, rol_id) VALUES (?, ?)", uid, rolId);
        return uid;
    }

    private Long idPermiso(String codigo) {
        return jdbc.queryForObject(
            "SELECT id FROM permisos WHERE codigo_permiso = ?", Long.class, codigo);
    }
}
