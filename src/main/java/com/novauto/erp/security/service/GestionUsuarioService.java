package com.novauto.erp.security.service;

import com.novauto.erp.security.domain.*;
import com.novauto.erp.security.repository.*;
import com.novauto.erp.security.web.dto.*;
import com.novauto.erp.shared.exception.RecursoNoEncontradoException;
import com.novauto.erp.shared.exception.ReglaNegocioException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

/**
 * Gestión administrativa de usuarios: creación, asignación de roles y de permisos
 * directos (GRANT/DENY). Aquí se administra la parte híbrida del RBAC.
 */
@Service
public class GestionUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PermisoRepository permisoRepository;
    private final UsuarioPermisoDirectoRepository permisoDirectoRepository;
    private final SucursalRepository sucursalRepository;
    private final PasswordEncoder passwordEncoder;

    public GestionUsuarioService(UsuarioRepository usuarioRepository,
                                 RolRepository rolRepository,
                                 PermisoRepository permisoRepository,
                                 UsuarioPermisoDirectoRepository permisoDirectoRepository,
                                 SucursalRepository sucursalRepository,
                                 PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.permisoRepository = permisoRepository;
        this.permisoDirectoRepository = permisoDirectoRepository;
        this.sucursalRepository = sucursalRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(UsuarioResponse::de).toList();
    }

    /** Crear un nuevo usuario en el sistema con sus roles y sucursal */
    @Transactional
    public UsuarioResponse crearUsuario(CrearUsuarioRequest req) {
        if (usuarioRepository.existsByUsername(req.username())) {
            throw new ReglaNegocioException("El nombre de usuario '" + req.username() + "' ya está registrado.");
        }
        if (usuarioRepository.existsByEmail(req.email())) {
            throw new ReglaNegocioException("El correo electrónico '" + req.email() + "' ya está registrado.");
        }

        Usuario u = new Usuario();
        u.setUsername(req.username());
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setEmail(req.email());
        u.setNombreCompleto(req.nombreCompleto());
        u.setEsSuperusuario(req.esSuperusuario());
        u.setEstado("ACTIVO");

        if (req.sucursalId() != null) {
            var sucursal = sucursalRepository.findById(req.sucursalId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Sucursal no encontrada: " + req.sucursalId()));
            u.setSucursal(sucursal);
        }

        if (req.roles() != null && !req.roles().isEmpty()) {
            var rolesAsignados = new HashSet<Rol>();
            for (String nombreRol : req.roles()) {
                rolRepository.findByNombre(nombreRol).ifPresent(rolesAsignados::add);
            }
            u.setRoles(rolesAsignados);
        }

        usuarioRepository.save(u);
        return UsuarioResponse.de(u);
    }

    /** Asigna (reemplaza) el conjunto de roles de un usuario. */
    @Transactional
    public UsuarioResponse asignarRoles(Long usuarioId, List<Long> rolesIds) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + usuarioId));
        var roles = rolesIds.stream()
            .map(id -> rolRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Rol no encontrado: " + id)))
            .toList();
        usuario.setRoles(new HashSet<>(roles));
        usuarioRepository.save(usuario);
        return UsuarioResponse.de(usuario);
    }

    /** Obtener la lista de permisos directos asignados a un usuario */
    @Transactional(readOnly = true)
    public List<PermisoDirectoResponse> obtenerPermisosDirectos(Long usuarioId) {
        return permisoDirectoRepository.findByPkUsuarioId(usuarioId).stream()
            .map(pd -> new PermisoDirectoResponse(pd.getPk().getPermisoId(), pd.getTipoConcesion()))
            .toList();
    }

    /**
     * Asigna un permiso directo GRANT o DENY a un usuario. Si ya existía uno
     * para ese permiso, se actualiza su tipo (no se duplica).
     */
    @Transactional
    public void asignarPermisoDirecto(Long usuarioId, PermisoDirectoRequest req, Long asignadoPor) {
        if (!req.tipoConcesion().equals("GRANT") && !req.tipoConcesion().equals("DENY")) {
            throw new ReglaNegocioException("tipoConcesion debe ser GRANT o DENY");
        }
        usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + usuarioId));
        permisoRepository.findById(req.permisoId())
            .orElseThrow(() -> new RecursoNoEncontradoException("Permiso no encontrado: " + req.permisoId()));

        var pk = new UsuarioPermisoDirecto.Pk(usuarioId, req.permisoId());
        var existente = permisoDirectoRepository.findById(pk).orElse(null);
        if (existente != null) {
            existente.setTipoConcesion(req.tipoConcesion());
            permisoDirectoRepository.save(existente);
        } else {
            permisoDirectoRepository.save(
                new UsuarioPermisoDirecto(usuarioId, req.permisoId(), req.tipoConcesion(), asignadoPor));
        }
    }

    /** Elimina un permiso directo (vuelve a regir solo lo que dictan los roles). */
    @Transactional
    public void quitarPermisoDirecto(Long usuarioId, Long permisoId) {
        permisoDirectoRepository.deleteByPkUsuarioIdAndPkPermisoId(usuarioId, permisoId);
    }

    @Transactional(readOnly = true)
    public List<Permiso> catalogoPermisos() {
        return permisoRepository.findAll();
    }
}
