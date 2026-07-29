package com.novauto.erp.security.jwt;

import com.novauto.erp.security.context.BranchContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Filtro que se ejecuta una vez por request. Su trabajo:
 *   1. Extraer el JWT del header Authorization: Bearer.
 *   2. Validarlo y reconstruir la Authentication con los permisos del claim
 *      (sin volver a la base — los permisos ya viajan en el token).
 *   3. Poblar el BranchContext con la sucursal del token para el filtrado
 *      multisucursal, y limpiarlo en el finally.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        // Sin token -> continúa; los endpoints protegidos rechazarán luego.
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            final String jwt = authHeader.substring(7);
            final String username = jwtService.extractUsername(jwt);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null
                    && jwtService.isTokenValid(jwt, username)) {

                // Authorities directamente desde el claim del token.
                List<SimpleGrantedAuthority> authorities = jwtService.extractPermisos(jwt).stream()
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());

                var authToken = new UsernamePasswordAuthenticationToken(username, null, authorities);
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);

                // Poblar contexto multisucursal.
                if (jwtService.extractGlobal(jwt)) {
                    BranchContext.setGlobal();
                } else {
                    BranchContext.setSucursal(jwtService.extractSucursalId(jwt));
                }
            }

            filterChain.doFilter(request, response);

        } finally {
            // CRÍTICO: limpiar el ThreadLocal para no filtrar contexto entre
            // requests que reutilizan el mismo hilo del pool.
            BranchContext.clear();
        }
    }
}
