package com.novauto.erp.contrato.service;

import com.novauto.erp.contrato.domain.Contrato;
import com.novauto.erp.contrato.dto.*;
import com.novauto.erp.contrato.repository.ContratoRepository;
import com.novauto.erp.security.context.BranchContext;
import com.novauto.erp.shared.dto.BranchSpecifications;
import com.novauto.erp.shared.exception.RecursoNoEncontradoException;
import com.novauto.erp.shared.exception.ReglaNegocioException;
import com.novauto.erp.shared.storage.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Lógica de contratos, con máquina de estados simple y anexos en Cloudinary.
 *
 * Transiciones válidas:
 *   BORRADOR -> FIRMADO (requiere permiso CONTRATO_APPROVE)
 *   FIRMADO  -> LIQUIDADO
 *   BORRADOR/FIRMADO -> ANULADO
 */
@Service
public class ContratoService {

    private final ContratoRepository contratoRepository;
    private final ArchivoRepository archivoRepository;
    private final CloudinaryService cloudinaryService;

    public ContratoService(ContratoRepository contratoRepository,
                           ArchivoRepository archivoRepository,
                           CloudinaryService cloudinaryService) {
        this.contratoRepository = contratoRepository;
        this.archivoRepository = archivoRepository;
        this.cloudinaryService = cloudinaryService;
    }

    @Transactional(readOnly = true)
    public Page<ContratoResponse> listar(Pageable pageable) {
        return contratoRepository
            .findAll(BranchSpecifications.<Contrato>deSucursalActual(), pageable)
            .map(ContratoResponse::de);
    }

    @Transactional(readOnly = true)
    public ContratoResponse obtener(Long id) {
        return ContratoResponse.de(buscarConAcceso(id));
    }

    @Transactional
    public ContratoResponse crear(ContratoRequest req) {
        Long sucursalId = BranchContext.isGlobal() ? 1L : BranchContext.getSucursalId();
        Contrato c = new Contrato();
        c.setClienteId(req.clienteId());
        c.setVehiculoId(req.vehiculoId());
        c.setVendedorId(req.vendedorId());
        c.setMontoTotal(req.montoTotal());
        c.setObservaciones(req.observaciones());
        c.setSucursalId(sucursalId);
        // Número secuencial por sucursal (simplificado).
        long secuencia = contratoRepository.countBySucursalId(sucursalId) + 1;
        c.setNumero(String.format("CT-%d-%05d", sucursalId, secuencia));
        return ContratoResponse.de(contratoRepository.save(c));
    }

    /** Cambia el estado del contrato validando transiciones permitidas. */
    @Transactional
    public ContratoResponse cambiarEstado(Long id, String nuevoEstado) {
        Contrato c = buscarConAcceso(id);
        validarTransicion(c.getEstado(), nuevoEstado);
        c.setEstado(nuevoEstado);
        c.marcarActualizado();
        return ContratoResponse.de(contratoRepository.save(c));
    }

    /** Sube un anexo digitalizado (PDF) del contrato a Cloudinary. */
    @Transactional
    public String subirAnexo(Long contratoId, MultipartFile file) {
        Contrato c = buscarConAcceso(contratoId);
        UploadResult up = cloudinaryService.upload(file, "contratos/" + contratoId, "raw");
        archivoRepository.save(new Archivo(up, "CONTRATO", contratoId, "ANEXO", c.getSucursalId(), null));
        return up.secureUrl();
    }

    private void validarTransicion(String actual, String nuevo) {
        boolean valido = switch (actual) {
            case "BORRADOR" -> nuevo.equals("FIRMADO") || nuevo.equals("ANULADO");
            case "FIRMADO"  -> nuevo.equals("LIQUIDADO") || nuevo.equals("ANULADO");
            default -> false;
        };
        if (!valido) {
            throw new ReglaNegocioException(
                "Transición de estado no permitida: " + actual + " -> " + nuevo);
        }
    }

    private Contrato buscarConAcceso(Long id) {
        Contrato c = contratoRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Contrato no encontrado: " + id));
        if (!BranchContext.isGlobal() && !c.getSucursalId().equals(BranchContext.getSucursalId())) {
            throw new RecursoNoEncontradoException("Contrato no encontrado: " + id);
        }
        return c;
    }
}
