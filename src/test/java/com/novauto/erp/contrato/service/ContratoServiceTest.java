package com.novauto.erp.contrato.service;

import com.novauto.erp.contrato.domain.Contrato;
import com.novauto.erp.contrato.repository.ContratoRepository;
import com.novauto.erp.security.context.BranchContext;
import com.novauto.erp.shared.exception.ReglaNegocioException;
import com.novauto.erp.shared.storage.ArchivoRepository;
import com.novauto.erp.shared.storage.CloudinaryService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests de la máquina de estados de contratos. Verifican que solo se permiten
 * las transiciones válidas:
 *   BORRADOR -> FIRMADO | ANULADO
 *   FIRMADO  -> LIQUIDADO | ANULADO
 * y que cualquier otra transición es rechazada.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ContratoService — máquina de estados")
class ContratoServiceTest {

    @Mock private ContratoRepository contratoRepository;
    @Mock private ArchivoRepository archivoRepository;
    @Mock private CloudinaryService cloudinaryService;

    private ContratoService service;

    @BeforeEach
    void setUp() {
        service = new ContratoService(contratoRepository, archivoRepository, cloudinaryService);
        // Contexto global para que buscarConAcceso no filtre por sucursal.
        BranchContext.setGlobal();
    }

    @AfterEach
    void tearDown() {
        BranchContext.clear();
    }

    /** Crea un contrato en memoria con un estado dado, usando reflexión para
     *  poder fijar campos privados sin exponer setters de test. */
    private Contrato contratoEnEstado(String estado) {
        Contrato c = new Contrato();
        c.setEstado(estado);
        c.setSucursalId(1L);
        setId(c, 1L);
        return c;
    }

    private void setId(Contrato c, Long id) {
        try {
            Field f = Contrato.class.getDeclaredField("id");
            f.setAccessible(true);
            f.set(c, id);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("BORRADOR -> FIRMADO es válido")
    void borradorAFirmado_ok() {
        Contrato c = contratoEnEstado("BORRADOR");
        when(contratoRepository.findById(1L)).thenReturn(Optional.of(c));
        when(contratoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var resp = service.cambiarEstado(1L, "FIRMADO");

        assertThat(resp.estado()).isEqualTo("FIRMADO");
    }

    @Test
    @DisplayName("FIRMADO -> LIQUIDADO es válido")
    void firmadoALiquidado_ok() {
        Contrato c = contratoEnEstado("FIRMADO");
        when(contratoRepository.findById(1L)).thenReturn(Optional.of(c));
        when(contratoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var resp = service.cambiarEstado(1L, "LIQUIDADO");

        assertThat(resp.estado()).isEqualTo("LIQUIDADO");
    }

    @Test
    @DisplayName("BORRADOR -> LIQUIDADO es inválido (no se puede saltar FIRMADO)")
    void borradorALiquidado_falla() {
        Contrato c = contratoEnEstado("BORRADOR");
        when(contratoRepository.findById(1L)).thenReturn(Optional.of(c));

        assertThatThrownBy(() -> service.cambiarEstado(1L, "LIQUIDADO"))
            .isInstanceOf(ReglaNegocioException.class)
            .hasMessageContaining("no permitida");

        verify(contratoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Un contrato LIQUIDADO no admite más transiciones")
    void liquidadoEsTerminal() {
        Contrato c = contratoEnEstado("LIQUIDADO");
        when(contratoRepository.findById(1L)).thenReturn(Optional.of(c));

        assertThatThrownBy(() -> service.cambiarEstado(1L, "ANULADO"))
            .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    @DisplayName("El número de contrato se genera con formato CT-{sucursal}-{secuencia}")
    void numeroContrato_formatoCorrecto() {
        when(contratoRepository.countBySucursalId(1L)).thenReturn(4L); // ya hay 4
        when(contratoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var req = new com.novauto.erp.contrato.dto.ContratoRequest(
            5L, 7L, 3L, new java.math.BigDecimal("15000.00"), "Contado");
        var resp = service.crear(req);

        // El quinto contrato de la sucursal 1 -> CT-1-00005
        assertThat(resp.numero()).isEqualTo("CT-1-00005");
        assertThat(resp.estado()).isEqualTo("BORRADOR"); // arranca en BORRADOR
    }
}
