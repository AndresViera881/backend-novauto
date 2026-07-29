package com.novauto.erp.vendedor.web;

import com.novauto.erp.shared.dto.PageResponse;
import com.novauto.erp.vendedor.dto.*;
import com.novauto.erp.vendedor.service.VendedorService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vendedores")
public class VendedorController {

    private final VendedorService vendedorService;

    public VendedorController(VendedorService vendedorService) {
        this.vendedorService = vendedorService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('VENDEDOR_VIEW')")
    public PageResponse<VendedorResponse> listar(Pageable pageable) {
        return PageResponse.de(vendedorService.listar(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('VENDEDOR_VIEW')")
    public VendedorResponse obtener(@PathVariable Long id) {
        return vendedorService.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('VENDEDOR_CREATE')")
    public ResponseEntity<VendedorResponse> crear(@Valid @RequestBody VendedorRequest req) {
        return ResponseEntity.ok(vendedorService.crear(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('VENDEDOR_UPDATE')")
    public VendedorResponse actualizar(@PathVariable Long id, @Valid @RequestBody VendedorRequest req) {
        return vendedorService.actualizar(id, req);
    }
}
