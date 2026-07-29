package com.novauto.erp.security.jwt;

import com.novauto.erp.security.service.NovautoUserDetails;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Servicio de generación y validación de JWT.
 *
 * DECISIÓN DE ARQUITECTURA: el access token incluye un claim "permisos" con la
 * lista consolidada de authorities efectivas. Así, en cada request NO hay que
 * consultar la base para saber qué puede hacer el usuario: los permisos viajan
 * firmados en el token. El costo es que revocar un permiso surte efecto al
 * renovar (máx. 15 min). Además incluimos "sucursalId" y "global" para poblar
 * el BranchContext sin tocar la base.
 */
@Service
public class JwtService {

    private final SecretKey key;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtService(
            @Value("${novauto.security.jwt.secret}") String secret,
            @Value("${novauto.security.jwt.access-expiration-ms}") long accessExpirationMs,
            @Value("${novauto.security.jwt.refresh-expiration-ms}") long refreshExpirationMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpirationMs = accessExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    /** Genera el access token con permisos + contexto de sucursal. */
    public String generateAccessToken(NovautoUserDetails user) {
        List<String> permisos = user.getAuthorities().stream()
            .map(a -> a.getAuthority())
            .collect(Collectors.toList());

        Map<String, Object> claims = new HashMap<>();
        claims.put("uid", user.getId());
        claims.put("permisos", permisos);
        claims.put("sucursalId", user.getSucursalId()); // null si global
        claims.put("global", user.isEsSuperusuario());

        return buildToken(claims, user.getUsername(), accessExpirationMs);
    }

    /** Refresh token: mínimo, sin permisos (solo identifica al usuario). */
    public String generateRefreshToken(NovautoUserDetails user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("uid", user.getId());
        claims.put("type", "refresh");
        return buildToken(claims, user.getUsername(), refreshExpirationMs);
    }

    private String buildToken(Map<String, Object> claims, String subject, long expirationMs) {
        Date now = new Date();
        return Jwts.builder()
            .claims(claims)
            .subject(subject)
            .issuedAt(now)
            .expiration(new Date(now.getTime() + expirationMs))
            .signWith(key)
            .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    @SuppressWarnings("unchecked")
    public List<String> extractPermisos(String token) {
        Object p = extractAllClaims(token).get("permisos");
        return p instanceof List ? (List<String>) p : List.of();
    }

    public Long extractSucursalId(String token) {
        Object v = extractAllClaims(token).get("sucursalId");
        return v != null ? ((Number) v).longValue() : null;
    }

    public boolean extractGlobal(String token) {
        Object v = extractAllClaims(token).get("global");
        return Boolean.TRUE.equals(v);
    }

    public boolean isTokenValid(String token, String username) {
        return extractUsername(token).equals(username) && !isExpired(token);
    }

    private boolean isExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extractClaim(String token, Function<Claims, T> resolver) {
        return resolver.apply(extractAllClaims(token));
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
