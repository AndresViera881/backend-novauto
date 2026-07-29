package com.novauto.erp.security.web;

import com.novauto.erp.security.domain.Permiso;
import com.novauto.erp.security.service.GestionUsuarioService;
import com.novauto.erp.security.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API administrativa de usuarios, roles y permisos directos (RBAC híbrido).
 * Protegido con los permisos USUARIO_VIEW, USUARIO_CREATE y USUARIO_PERMISOS.
 */
@RestController
@RequestMapping("/api/admin/usuarios")
public class GestionUsuarioController {

    private final GestionUsuarioService gestionService;

    public GestionUsuarioController(GestionUsuarioService gestionService) {
        this.gestionService = gestionService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('USUARIO_VIEW')")
    public List<UsuarioResponse> listar() {
        return gestionService.listar();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('USUARIO_PERMISOS')")
    public ResponseEntity<UsuarioResponse> crearUsuario(@Valid @RequestBody CrearUsuarioRequest req) {
        return ResponseEntity.ok(gestionService.crearUsuario(req));
    }

    @GetMapping("/permisos/catalogo")
    @PreAuthorize("hasAuthority('USUARIO_PERMISOS')")
    public List<Permiso> catalogoPermisos() {
        return gestionService.catalogoPermisos();
    }

    @GetMapping("/{id}/permisos-directos")
    @PreAuthorize("hasAuthority('USUARIO_PERMISOS')")
    public List<PermisoDirectoResponse> obtenerPermisosDirectos(@PathVariable Long id) {
        return gestionService.obtenerPermisosDirectos(id);
    }

    @PutMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('USUARIO_PERMISOS')")
    public UsuarioResponse asignarRoles(@PathVariable Long id, @RequestBody List<Long> rolesIds) {
        return gestionService.asignarRoles(id, rolesIds);
    }

    /** Asignar GRANT/DENY directo. */
    @PostMapping("/{id}/permisos-directos")
    @PreAuthorize("hasAuthority('USUARIO_PERMISOS')")
    public ResponseEntity<Void> asignarPermisoDirecto(@PathVariable Long id,
            @Valid @RequestBody PermisoDirectoRequest req) {
        gestionService.asignarPermisoDirecto(id, req, null);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/permisos-directos/{permisoId}")
    @PreAuthorize("hasAuthority('USUARIO_PERMISOS')")
    public ResponseEntity<Void> quitarPermisoDirecto(@PathVariable Long id, @PathVariable Long permisoId) {
        gestionService.quitarPermisoDirecto(id, permisoId);
        return ResponseEntity.noContent().build();
    }
}
