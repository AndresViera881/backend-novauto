package com.novauto.erp.sucursal.service;

import com.novauto.erp.security.domain.Sucursal;
import com.novauto.erp.security.repository.SucursalRepository;
import com.novauto.erp.shared.exception.RecursoNoEncontradoException;
import com.novauto.erp.sucursal.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CRUD de sucursales. Solo el superusuario global suele gestionarlas, por eso
 * NO se aplica filtro multisucursal aquí (se ven todas). El acceso se limita
 * por permiso en el controller.
 */
@Service
public class SucursalService {

    private final SucursalRepository sucursalRepository;

    public SucursalService(SucursalRepository sucursalRepository) {
        this.sucursalRepository = sucursalRepository;
    }

    @Transactional(readOnly = true)
    public List<SucursalResponse> listar() {
        return sucursalRepository.findAll().stream().map(SucursalResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public SucursalResponse obtener(Long id) {
        return SucursalResponse.de(sucursalRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Sucursal no encontrada: " + id)));
    }
}
