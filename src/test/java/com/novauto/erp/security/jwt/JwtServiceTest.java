package com.novauto.erp.security.jwt;

import com.novauto.erp.security.service.NovautoUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests del JwtService: verifican que los claims (permisos, sucursalId, global)
 * viajan correctamente en el token y se recuperan al parsearlo.
 */
@DisplayName("JwtService — generación y lectura de claims")
class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        // Secret de al menos 32 bytes para HS256 y expiraciones de prueba.
        jwtService = new JwtService(
            "clave-de-prueba-para-tests-unitarios-de-al-menos-32-bytes",
            900000L,     // 15 min
            604800000L   // 7 días
        );
    }

    private NovautoUserDetails usuarioConPermisos(Long sucursalId, boolean global, String... permisos) {
        var authorities = List.of(permisos).stream()
            .map(SimpleGrantedAuthority::new).toList();
        return new NovautoUserDetails(
            7L, "asesor01", "hash", sucursalId, global, true, authorities);
    }

    @Test
    @DisplayName("El access token incluye los permisos efectivos como claim")
    void accessToken_incluyePermisos() {
        var user = usuarioConPermisos(1L, false, "VEHICULO_VIEW", "CLIENTE_CREATE");

        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.extractUsername(token)).isEqualTo("asesor01");
        assertThat(jwtService.extractPermisos(token))
            .containsExactlyInAnyOrder("VEHICULO_VIEW", "CLIENTE_CREATE");
    }

    @Test
    @DisplayName("El token de un usuario de sucursal lleva sucursalId y global=false")
    void token_llevaSucursal() {
        var user = usuarioConPermisos(5L, false, "VEHICULO_VIEW");

        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.extractSucursalId(token)).isEqualTo(5L);
        assertThat(jwtService.extractGlobal(token)).isFalse();
    }

    @Test
    @DisplayName("El token de un superusuario lleva global=true")
    void token_superusuarioGlobal() {
        var user = usuarioConPermisos(null, true, "VEHICULO_VIEW");

        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.extractGlobal(token)).isTrue();
        assertThat(jwtService.extractSucursalId(token)).isNull();
    }

    @Test
    @DisplayName("Un token recién emitido es válido para su usuario")
    void token_esValido() {
        var user = usuarioConPermisos(1L, false, "VEHICULO_VIEW");
        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.isTokenValid(token, "asesor01")).isTrue();
        assertThat(jwtService.isTokenValid(token, "otro_usuario")).isFalse();
    }

    @Test
    @DisplayName("El refresh token identifica al usuario pero no lleva permisos")
    void refreshToken_sinPermisos() {
        var user = usuarioConPermisos(1L, false, "VEHICULO_VIEW", "CLIENTE_CREATE");

        String refresh = jwtService.generateRefreshToken(user);

        assertThat(jwtService.extractUsername(refresh)).isEqualTo("asesor01");
        assertThat(jwtService.extractPermisos(refresh)).isEmpty();
    }
}
