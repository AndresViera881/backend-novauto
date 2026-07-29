package com.novauto.erp.cliente.service;

import com.novauto.erp.cliente.domain.Cliente;
import com.novauto.erp.cliente.dto.*;
import com.novauto.erp.cliente.repository.ClienteRepository;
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

/** Lógica de clientes + subida de documentos (cédula, papeleta) a Cloudinary. */
@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ArchivoRepository archivoRepository;
    private final CloudinaryService cloudinaryService;

    public ClienteService(ClienteRepository clienteRepository,
                          ArchivoRepository archivoRepository,
                          CloudinaryService cloudinaryService) {
        this.clienteRepository = clienteRepository;
        this.archivoRepository = archivoRepository;
        this.cloudinaryService = cloudinaryService;
    }

    @Transactional(readOnly = true)
    public Page<ClienteResponse> listar(Pageable pageable) {
        return clienteRepository
            .findAll(BranchSpecifications.<Cliente>deSucursalActual(), pageable)
            .map(ClienteResponse::de);
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id) {
        return ClienteResponse.de(buscarConAcceso(id));
    }

    @Transactional
    public ClienteResponse crear(ClienteRequest req) {
        Long sucursalId = sucursalActual();
        if (clienteRepository.existsByIdentificacionAndSucursalId(req.identificacion(), sucursalId)) {
            throw new ReglaNegocioException("Ya existe un cliente con esa identificación en la sucursal");
        }
        Cliente c = new Cliente();
        aplicar(c, req);
        c.setSucursalId(sucursalId);
        return ClienteResponse.de(clienteRepository.save(c));
    }

    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest req) {
        Cliente c = buscarConAcceso(id);
        aplicar(c, req);
        c.marcarActualizado();
        return ClienteResponse.de(clienteRepository.save(c));
    }

    @Transactional
    public void eliminar(Long id) {
        clienteRepository.delete(buscarConAcceso(id));
    }

    /** Sube un documento del cliente (categoria: CEDULA, PAPELETA, PLANILLA...). */
    @Transactional
    public String subirDocumento(Long clienteId, MultipartFile file, String categoria) {
        Cliente c = buscarConAcceso(clienteId);
        // Los documentos suelen ser PDF -> resource_type "raw"; imágenes -> "image".
        String tipo = (file.getContentType() != null && file.getContentType().contains("pdf")) ? "raw" : "image";
        UploadResult up = cloudinaryService.upload(file, "clientes/" + clienteId, tipo);
        archivoRepository.save(new Archivo(up, "CLIENTE", clienteId, categoria, c.getSucursalId(), null));
        return up.secureUrl();
    }

    private Long sucursalActual() {
        if (BranchContext.isGlobal()) return 1L; // matriz por defecto para superuser
        Long s = BranchContext.getSucursalId();
        if (s == null) throw new ReglaNegocioException("El usuario no tiene sucursal asignada");
        return s;
    }

    private Cliente buscarConAcceso(Long id) {
        Cliente c = clienteRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado: " + id));
        if (!BranchContext.isGlobal() && !c.getSucursalId().equals(BranchContext.getSucursalId())) {
            throw new RecursoNoEncontradoException("Cliente no encontrado: " + id);
        }
        return c;
    }

    private void aplicar(Cliente c, ClienteRequest req) {
        c.setIdentificacion(req.identificacion());
        if (req.tipoIdentificacion() != null) c.setTipoIdentificacion(req.tipoIdentificacion());
        c.setNombres(req.nombres());
        c.setApellidos(req.apellidos());
        c.setEmail(req.email());
        c.setTelefono(req.telefono());
        c.setDireccion(req.direccion());
        c.setCiudad(req.ciudad());
        c.setReferencias(req.referencias());
    }
}
