package com.novauto.erp.vehiculo.web;

import com.novauto.erp.shared.dto.PageResponse;
import com.novauto.erp.vehiculo.dto.*;
import com.novauto.erp.vehiculo.service.VehiculoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * API REST de vehículos.
 *
 * EVALUACIÓN DE PERMISOS: cada endpoint se protege con @PreAuthorize y la
 * authority correspondiente. Spring Security compara contra las authorities
 * que el JwtAuthenticationFilter cargó desde el claim del token. Este es el
 * ejemplo canónico de validación de permisos por anotación que pide el proyecto.
 */
@RestController
@RequestMapping("/api/vehiculos")
public class VehiculoController {

    private final VehiculoService vehiculoService;

    public VehiculoController(VehiculoService vehiculoService) {
        this.vehiculoService = vehiculoService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('VEHICULO_VIEW')")
    public PageResponse<VehiculoResponse> listar(Pageable pageable) {
        return PageResponse.de(vehiculoService.listar(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('VEHICULO_VIEW')")
    public VehiculoResponse obtener(@PathVariable Long id) {
        return vehiculoService.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('VEHICULO_CREATE')")
    public ResponseEntity<VehiculoResponse> crear(@Valid @RequestBody VehiculoRequest req) {
        return ResponseEntity.ok(vehiculoService.crear(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('VEHICULO_UPDATE')")
    public VehiculoResponse actualizar(@PathVariable Long id, @Valid @RequestBody VehiculoRequest req) {
        return vehiculoService.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('VEHICULO_DELETE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        vehiculoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Galería (Cloudinary) ----

    /** Sube una foto (multipart) a la galería del vehículo. */
    @PostMapping("/{id}/fotos")
    @PreAuthorize("hasAuthority('VEHICULO_UPDATE')")
    public FotoResponse subirFoto(@PathVariable Long id,
                                  @RequestParam("file") MultipartFile file,
                                  @RequestParam(defaultValue = "false") boolean principal) {
        return vehiculoService.subirFoto(id, file, principal);
    }

    @GetMapping("/{id}/fotos")
    @PreAuthorize("hasAuthority('VEHICULO_VIEW')")
    public List<FotoResponse> listarFotos(@PathVariable Long id) {
        return vehiculoService.listarFotos(id);
    }
}
