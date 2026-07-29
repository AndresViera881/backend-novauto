package com.novauto.erp.vehiculo.service;

import com.novauto.erp.security.context.BranchContext;
import com.novauto.erp.shared.dto.BranchSpecifications;
import com.novauto.erp.shared.exception.RecursoNoEncontradoException;
import com.novauto.erp.shared.exception.ReglaNegocioException;
import com.novauto.erp.shared.storage.*;
import com.novauto.erp.vehiculo.domain.*;
import com.novauto.erp.vehiculo.dto.*;
import com.novauto.erp.vehiculo.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Lógica de negocio de vehículos, incluyendo galería en Cloudinary.
 *
 * FILTRO MULTISUCURSAL: todas las lecturas usan BranchSpecifications, que
 * aplica el sucursal_id del BranchContext (o nada, si es superusuario global).
 * Las escrituras asignan la sucursal del usuario en sesión.
 */
@Service
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;
    private final VehiculoFotoRepository fotoRepository;
    private final ArchivoRepository archivoRepository;
    private final CloudinaryService cloudinaryService;

    public VehiculoService(VehiculoRepository vehiculoRepository,
                           VehiculoFotoRepository fotoRepository,
                           ArchivoRepository archivoRepository,
                           CloudinaryService cloudinaryService) {
        this.vehiculoRepository = vehiculoRepository;
        this.fotoRepository = fotoRepository;
        this.archivoRepository = archivoRepository;
        this.cloudinaryService = cloudinaryService;
    }

    /** Listado paginado filtrado por sucursal del usuario. */
    @Transactional(readOnly = true)
    public Page<VehiculoResponse> listar(Pageable pageable) {
        return vehiculoRepository
            .findAll(BranchSpecifications.<Vehiculo>deSucursalActual(), pageable)
            .map(VehiculoResponse::de);
    }

    @Transactional(readOnly = true)
    public VehiculoResponse obtener(Long id) {
        return VehiculoResponse.de(buscarConAcceso(id));
    }

    @Transactional
    public VehiculoResponse crear(VehiculoRequest req) {
        if (req.vin() != null && vehiculoRepository.existsByVin(req.vin())) {
            throw new ReglaNegocioException("Ya existe un vehículo con el VIN " + req.vin());
        }
        Vehiculo v = new Vehiculo();
        aplicar(v, req);
        // La sucursal del vehículo es la del usuario en sesión (o la enviada si
        // es superusuario global; aquí simplificado a la del contexto).
        Long sucursalId = BranchContext.isGlobal() ? null : BranchContext.getSucursalId();
        if (sucursalId == null && !BranchContext.isGlobal()) {
            throw new ReglaNegocioException("El usuario no tiene sucursal asignada");
        }
        v.setSucursalId(sucursalId != null ? sucursalId : 1L); // fallback matriz para superuser
        return VehiculoResponse.de(vehiculoRepository.save(v));
    }

    @Transactional
    public VehiculoResponse actualizar(Long id, VehiculoRequest req) {
        Vehiculo v = buscarConAcceso(id);
        aplicar(v, req);
        v.marcarActualizado();
        return VehiculoResponse.de(vehiculoRepository.save(v));
    }

    @Transactional
    public void eliminar(Long id) {
        Vehiculo v = buscarConAcceso(id);
        // Borrar fotos de Cloudinary antes de eliminar el vehículo.
        for (VehiculoFoto f : fotoRepository.findByVehiculoIdOrderByOrden(id)) {
            archivoRepository.findById(f.getArchivoId()).ifPresent(a ->
                cloudinaryService.delete(a.getPublicId(), a.getTipoRecurso()));
        }
        vehiculoRepository.delete(v);
    }

    // ------------------- GALERÍA -------------------

    /** Sube una foto a Cloudinary y la asocia al vehículo. */
    @Transactional
    public FotoResponse subirFoto(Long vehiculoId, MultipartFile file, boolean principal) {
        Vehiculo v = buscarConAcceso(vehiculoId);

        UploadResult up = cloudinaryService.upload(file, "vehiculos/" + vehiculoId, "image");
        Archivo archivo = archivoRepository.save(
            new Archivo(up, "VEHICULO", vehiculoId, "FOTO", v.getSucursalId(), null));

        // Si se marca principal, se limpia la marca de las demás.
        if (principal) fotoRepository.limpiarPrincipal(vehiculoId);

        int orden = fotoRepository.findByVehiculoIdOrderByOrden(vehiculoId).size();
        VehiculoFoto foto = fotoRepository.save(
            new VehiculoFoto(vehiculoId, archivo.getId(), orden, principal));

        return new FotoResponse(foto.getId(), archivo.getId(), archivo.getSecureUrl(),
            foto.getOrden(), foto.isEsPrincipal());
    }

    @Transactional(readOnly = true)
    public List<FotoResponse> listarFotos(Long vehiculoId) {
        buscarConAcceso(vehiculoId);
        return fotoRepository.findByVehiculoIdOrderByOrden(vehiculoId).stream()
            .map(f -> {
                Archivo a = archivoRepository.findById(f.getArchivoId()).orElseThrow();
                return new FotoResponse(f.getId(), a.getId(), a.getSecureUrl(),
                    f.getOrden(), f.isEsPrincipal());
            })
            .toList();
    }

    // ------------------- HELPERS -------------------

    /**
     * Busca el vehículo y valida que pertenezca a la sucursal del usuario
     * (salvo superusuario global). Evita que un usuario acceda a datos de otra
     * sucursal manipulando el id en la URL.
     */
    private Vehiculo buscarConAcceso(Long id) {
        Vehiculo v = vehiculoRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Vehículo no encontrado: " + id));
        if (!BranchContext.isGlobal()) {
            Long sucursalId = BranchContext.getSucursalId();
            if (!v.getSucursalId().equals(sucursalId)) {
                // Se responde 404 (no 403) para no revelar existencia en otra sucursal.
                throw new RecursoNoEncontradoException("Vehículo no encontrado: " + id);
            }
        }
        return v;
    }

    private void aplicar(Vehiculo v, VehiculoRequest req) {
        v.setMarca(req.marca());
        v.setModelo(req.modelo());
        v.setAnio(req.anio());
        v.setVersion(req.version());
        v.setColor(req.color());
        v.setPlaca(req.placa());
        v.setVin(req.vin());
        v.setKilometraje(req.kilometraje());
        v.setPrecioCompra(req.precioCompra());
        v.setPrecioVenta(req.precioVenta());
        if (req.estado() != null) v.setEstado(req.estado());
    }
}
