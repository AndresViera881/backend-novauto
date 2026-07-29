package com.novauto.erp.cliente.web;

import com.novauto.erp.cliente.dto.*;
import com.novauto.erp.cliente.service.ClienteService;
import com.novauto.erp.shared.dto.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CLIENTE_VIEW')")
    public PageResponse<ClienteResponse> listar(Pageable pageable) {
        return PageResponse.de(clienteService.listar(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('CLIENTE_VIEW')")
    public ClienteResponse obtener(@PathVariable Long id) {
        return clienteService.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CLIENTE_CREATE')")
    public ResponseEntity<ClienteResponse> crear(@Valid @RequestBody ClienteRequest req) {
        return ResponseEntity.ok(clienteService.crear(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('CLIENTE_UPDATE')")
    public ClienteResponse actualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequest req) {
        return clienteService.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('CLIENTE_DELETE')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        clienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /** Sube un documento del cliente a Cloudinary. */
    @PostMapping("/{id}/documentos")
    @PreAuthorize("hasAuthority('CLIENTE_UPDATE')")
    public ResponseEntity<String> subirDocumento(@PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "DOCUMENTO") String categoria) {
        return ResponseEntity.ok(clienteService.subirDocumento(id, file, categoria));
    }
}
