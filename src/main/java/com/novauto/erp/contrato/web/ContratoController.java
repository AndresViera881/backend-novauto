package com.novauto.erp.contrato.web;

import com.novauto.erp.contrato.dto.*;
import com.novauto.erp.contrato.service.ContratoService;
import com.novauto.erp.shared.dto.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/contratos")
public class ContratoController {

    private final ContratoService contratoService;

    public ContratoController(ContratoService contratoService) {
        this.contratoService = contratoService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CONTRATO_VIEW')")
    public PageResponse<ContratoResponse> listar(Pageable pageable) {
        return PageResponse.de(contratoService.listar(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('CONTRATO_VIEW')")
    public ContratoResponse obtener(@PathVariable Long id) {
        return contratoService.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CONTRATO_CREATE')")
    public ResponseEntity<ContratoResponse> crear(@Valid @RequestBody ContratoRequest req) {
        return ResponseEntity.ok(contratoService.crear(req));
    }

    /**
     * Firmar un contrato requiere el permiso especial CONTRATO_APPROVE.
     * Ejemplo de permiso más fino que el de creación: un ASESOR puede crear
     * borradores pero solo un GERENTE (o un asesor con GRANT directo) puede firmar.
     */
    @PatchMapping("/{id}/firmar")
    @PreAuthorize("hasAuthority('CONTRATO_APPROVE')")
    public ContratoResponse firmar(@PathVariable Long id) {
        return contratoService.cambiarEstado(id, "FIRMADO");
    }

    @PatchMapping("/{id}/liquidar")
    @PreAuthorize("hasAuthority('CONTRATO_UPDATE')")
    public ContratoResponse liquidar(@PathVariable Long id) {
        return contratoService.cambiarEstado(id, "LIQUIDADO");
    }

    @PatchMapping("/{id}/anular")
    @PreAuthorize("hasAuthority('CONTRATO_DELETE')")
    public ContratoResponse anular(@PathVariable Long id) {
        return contratoService.cambiarEstado(id, "ANULADO");
    }

    @PostMapping("/{id}/anexos")
    @PreAuthorize("hasAuthority('CONTRATO_UPDATE')")
    public ResponseEntity<String> subirAnexo(@PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(contratoService.subirAnexo(id, file));
    }
}
