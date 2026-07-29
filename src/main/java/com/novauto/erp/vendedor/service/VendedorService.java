package com.novauto.erp.vendedor.service;

import com.novauto.erp.security.context.BranchContext;
import com.novauto.erp.shared.dto.BranchSpecifications;
import com.novauto.erp.shared.exception.RecursoNoEncontradoException;
import com.novauto.erp.shared.exception.ReglaNegocioException;
import com.novauto.erp.vendedor.domain.Vendedor;
import com.novauto.erp.vendedor.dto.*;
import com.novauto.erp.vendedor.repository.VendedorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VendedorService {

    private final VendedorRepository vendedorRepository;

    public VendedorService(VendedorRepository vendedorRepository) {
        this.vendedorRepository = vendedorRepository;
    }

    @Transactional(readOnly = true)
    public Page<VendedorResponse> listar(Pageable pageable) {
        return vendedorRepository
            .findAll(BranchSpecifications.<Vendedor>deSucursalActual(), pageable)
            .map(VendedorResponse::de);
    }

    @Transactional
    public VendedorResponse crear(VendedorRequest req) {
        if (vendedorRepository.existsByIdentificacion(req.identificacion())) {
            throw new ReglaNegocioException("Ya existe un vendedor con esa identificación");
        }
        Vendedor v = new Vendedor();
        aplicar(v, req);
        v.setSucursalId(BranchContext.isGlobal() ? 1L : BranchContext.getSucursalId());
        return VendedorResponse.de(vendedorRepository.save(v));
    }

    @Transactional
    public VendedorResponse actualizar(Long id, VendedorRequest req) {
        Vendedor v = buscarConAcceso(id);
        aplicar(v, req);
        return VendedorResponse.de(vendedorRepository.save(v));
    }

    @Transactional(readOnly = true)
    public VendedorResponse obtener(Long id) {
        return VendedorResponse.de(buscarConAcceso(id));
    }

    private Vendedor buscarConAcceso(Long id) {
        Vendedor v = vendedorRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Vendedor no encontrado: " + id));
        if (!BranchContext.isGlobal() && !v.getSucursalId().equals(BranchContext.getSucursalId())) {
            throw new RecursoNoEncontradoException("Vendedor no encontrado: " + id);
        }
        return v;
    }

    private void aplicar(Vendedor v, VendedorRequest req) {
        v.setIdentificacion(req.identificacion());
        v.setNombres(req.nombres());
        v.setApellidos(req.apellidos());
        v.setEmail(req.email());
        v.setTelefono(req.telefono());
        v.setUsuarioId(req.usuarioId());
        if (req.metaMensual() != null) v.setMetaMensual(req.metaMensual());
        if (req.estado() != null) v.setEstado(req.estado());
    }
}
