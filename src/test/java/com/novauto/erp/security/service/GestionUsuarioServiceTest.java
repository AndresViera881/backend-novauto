package com.novauto.erp.security.service;

import com.novauto.erp.security.domain.*;
import com.novauto.erp.security.repository.*;
import com.novauto.erp.security.web.dto.PermisoDirectoRequest;
import com.novauto.erp.shared.exception.RecursoNoEncontradoException;
import com.novauto.erp.shared.exception.ReglaNegocioException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios del corazón del RBAC híbrido: la asignación de permisos
 * directos GRANT/DENY. Se usan mocks de los repositorios para aislar la lógica
 * de servicio (sin base de datos).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GestionUsuarioService — RBAC híbrido")
class GestionUsuarioServiceTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private RolRepository rolRepository;
    @Mock private PermisoRepository permisoRepository;
    @Mock private UsuarioPermisoDirectoRepository permisoDirectoRepository;

    @InjectMocks private GestionUsuarioService service;

    @Test
    @DisplayName("Asignar un GRANT nuevo crea un registro de permiso directo")
    void asignarGrantNuevo_creaRegistro() {
        // Arrange: el usuario y el permiso existen, y NO hay permiso directo previo.
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(mock(Usuario.class)));
        when(permisoRepository.findById(10L)).thenReturn(Optional.of(mock(Permiso.class)));
        when(permisoDirectoRepository.findById(any())).thenReturn(Optional.empty());

        var req = new PermisoDirectoRequest(10L, "GRANT");

        // Act
        service.asignarPermisoDirecto(1L, req, 99L);

        // Assert: se guarda un nuevo UsuarioPermisoDirecto con tipo GRANT.
        ArgumentCaptor<UsuarioPermisoDirecto> captor =
            ArgumentCaptor.forClass(UsuarioPermisoDirecto.class);
        verify(permisoDirectoRepository).save(captor.capture());
        assertThat(captor.getValue().getTipoConcesion()).isEqualTo("GRANT");
        assertThat(captor.getValue().getPk().getUsuarioId()).isEqualTo(1L);
        assertThat(captor.getValue().getPk().getPermisoId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("Reasignar un permiso existente ACTUALIZA el tipo, no duplica")
    void reasignarPermiso_actualizaTipo() {
        // Arrange: ya existe un GRANT directo para ese permiso.
        var existente = new UsuarioPermisoDirecto(1L, 10L, "GRANT", 99L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(mock(Usuario.class)));
        when(permisoRepository.findById(10L)).thenReturn(Optional.of(mock(Permiso.class)));
        when(permisoDirectoRepository.findById(any())).thenReturn(Optional.of(existente));

        // Act: ahora se pide DENY sobre el mismo permiso.
        service.asignarPermisoDirecto(1L, new PermisoDirectoRequest(10L, "DENY"), 99L);

        // Assert: el registro existente cambió a DENY (no se creó uno nuevo).
        assertThat(existente.getTipoConcesion()).isEqualTo("DENY");
        verify(permisoDirectoRepository).save(existente);
    }

    @Test
    @DisplayName("Un tipo de concesión inválido lanza ReglaNegocioException")
    void tipoInvalido_lanzaExcepcion() {
        var req = new PermisoDirectoRequest(10L, "MAYBE"); // ni GRANT ni DENY

        assertThatThrownBy(() -> service.asignarPermisoDirecto(1L, req, 99L))
            .isInstanceOf(ReglaNegocioException.class)
            .hasMessageContaining("GRANT o DENY");

        // No debe tocar la base si la validación falla.
        verifyNoInteractions(permisoDirectoRepository);
    }

    @Test
    @DisplayName("Asignar permiso a un usuario inexistente lanza 404")
    void usuarioInexistente_lanza404() {
        when(usuarioRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
            service.asignarPermisoDirecto(404L, new PermisoDirectoRequest(10L, "GRANT"), 99L))
            .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    @DisplayName("Quitar un permiso directo delega el borrado por PK compuesta")
    void quitarPermisoDirecto_borraPorPk() {
        service.quitarPermisoDirecto(1L, 10L);
        verify(permisoDirectoRepository).deleteByPkUsuarioIdAndPkPermisoId(1L, 10L);
    }
}
