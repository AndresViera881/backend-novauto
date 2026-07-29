package com.novauto.erp.sucursal.web;

import com.novauto.erp.sucursal.dto.*;
import com.novauto.erp.sucursal.service.SucursalService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sucursales")
public class SucursalController {

    private final SucursalService sucursalService;

    public SucursalController(SucursalService sucursalService) {
        this.sucursalService = sucursalService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SUCURSAL_VIEW')")
    public List<SucursalResponse> listar() {
        return sucursalService.listar();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SUCURSAL_VIEW')")
    public SucursalResponse obtener(@PathVariable Long id) {
        return sucursalService.obtener(id);
    }
}
