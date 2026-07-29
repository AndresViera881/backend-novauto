package com.novauto.erp.vehiculo.service;

import com.novauto.erp.security.context.BranchContext;
import com.novauto.erp.shared.exception.RecursoNoEncontradoException;
import com.novauto.erp.shared.exception.ReglaNegocioException;
import com.novauto.erp.shared.storage.ArchivoRepository;
import com.novauto.erp.shared.storage.CloudinaryService;
import com.novauto.erp.vehiculo.domain.Vehiculo;
import com.novauto.erp.vehiculo.dto.VehiculoRequest;
import com.novauto.erp.vehiculo.repository.VehiculoFotoRepository;
import com.novauto.erp.vehiculo.repository.VehiculoRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests del aislamiento multisucursal. El punto crítico: un usuario de la
 * sucursal A NO puede leer/editar un vehículo de la sucursal B, aunque conozca
 * su id. El servicio debe responder 404 (RecursoNoEncontrado) en ese caso.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("VehiculoService — aislamiento multisucursal")
class VehiculoServiceTest {

    @Mock private VehiculoRepository vehiculoRepository;
    @Mock private VehiculoFotoRepository fotoRepository;
    @Mock private ArchivoRepository archivoRepository;
    @Mock private CloudinaryService cloudinaryService;

    private VehiculoService service;

    @BeforeEach
    void setUp() {
        service = new VehiculoService(vehiculoRepository, fotoRepository,
            archivoRepository, cloudinaryService);
    }

    @AfterEach
    void tearDown() {
        BranchContext.clear();
    }

    private Vehiculo vehiculoDeSucursal(Long sucursalId) {
        Vehiculo v = new Vehiculo();
        v.setSucursalId(sucursalId);
        v.setMarca("Toyota"); v.setModelo("Corolla");
        try {
            Field f = Vehiculo.class.getDeclaredField("id");
            f.setAccessible(true);
            f.set(v, 50L);
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
        return v;
    }

    @Test
    @DisplayName("Usuario de sucursal 1 accede a un vehículo de su sucursal")
    void mismaSucursal_permite() {
        BranchContext.setSucursal(1L);
        when(vehiculoRepository.findById(50L)).thenReturn(Optional.of(vehiculoDeSucursal(1L)));

        var resp = service.obtener(50L);

        assertThat(resp.marca()).isEqualTo("Toyota");
    }

    @Test
    @DisplayName("Usuario de sucursal 1 NO accede a un vehículo de la sucursal 2 (404)")
    void otraSucursal_deniega() {
        BranchContext.setSucursal(1L);
        // El vehículo existe pero es de la sucursal 2.
        when(vehiculoRepository.findById(50L)).thenReturn(Optional.of(vehiculoDeSucursal(2L)));

        assertThatThrownBy(() -> service.obtener(50L))
            .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    @DisplayName("Superusuario global accede a vehículos de cualquier sucursal")
    void superusuarioGlobal_accedeATodo() {
        BranchContext.setGlobal();
        when(vehiculoRepository.findById(50L)).thenReturn(Optional.of(vehiculoDeSucursal(2L)));

        var resp = service.obtener(50L); // no lanza aunque sea de otra sucursal

        assertThat(resp.sucursalId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("Crear vehículo con VIN duplicado lanza ReglaNegocioException")
    void vinDuplicado_falla() {
        BranchContext.setSucursal(1L);
        when(vehiculoRepository.existsByVin("VIN123")).thenReturn(true);

        var req = new VehiculoRequest("Toyota", "Corolla", 2024, null, null, null,
            "VIN123", null, new BigDecimal("10000"), new BigDecimal("12000"), null);

        assertThatThrownBy(() -> service.crear(req))
            .isInstanceOf(ReglaNegocioException.class)
            .hasMessageContaining("VIN");
    }

    @Test
    @DisplayName("Crear vehículo asigna la sucursal del contexto")
    void crear_asignaSucursalDelContexto() {
        BranchContext.setSucursal(3L);
        when(vehiculoRepository.existsByVin(any())).thenReturn(false);
        when(vehiculoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var req = new VehiculoRequest("Kia", "Rio", 2023, null, null, null,
            "VIN-RIO-2023", null, new BigDecimal("8000"), new BigDecimal("9500"), null);
        var resp = service.crear(req);

        assertThat(resp.sucursalId()).isEqualTo(3L);
    }
}
