package com.novauto.erp.shared.validador;

import com.novauto.erp.shared.validador.dto.ValidacionIdentificacionResponse;
import com.novauto.erp.shared.validador.service.ValidadorIdentificacionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidadorIdentificacionServiceTest {

    private ValidadorIdentificacionService validadorService;

    @BeforeEach
    void setUp() {
        validadorService = new ValidadorIdentificacionService();
    }

    @Test
    void testCedulaValidaEcuador() {
        // Cédula válida Pichincha: 1721264263
        ValidacionIdentificacionResponse resp = validadorService.validar("1721264263", "CEDULA");
        assertTrue(resp.isValido());
        assertEquals("CEDULA", resp.getTipo());
        assertEquals("Pichincha", resp.getProvincia());
        assertTrue(resp.getMensaje().contains("Pichincha"));
    }

    @Test
    void testCedulaInvalidaDigitoVerificador() {
        // 1721264269 -> Dígito verificador 9 es incorrecto (debe ser 3)
        ValidacionIdentificacionResponse resp = validadorService.validar("1721264269", "CEDULA");
        assertFalse(resp.isValido());
        assertTrue(resp.getMensaje().contains("no coincide"));
    }

    @Test
    void testCedulaInvalidaProvincia() {
        // 9912345678 -> Provincia 99 no existe
        ValidacionIdentificacionResponse resp = validadorService.validar("9912345678", "CEDULA");
        assertFalse(resp.isValido());
        assertTrue(resp.getMensaje().contains("provincia"));
    }

    @Test
    void testRucPersonaNaturalValido() {
        // 1721264263001
        ValidacionIdentificacionResponse resp = validadorService.validar("1721264263001", "RUC");
        assertTrue(resp.isValido());
        assertEquals("RUC_PERSONA_NATURAL", resp.getTipoEspecifico());
        assertEquals("Pichincha", resp.getProvincia());
    }

    @Test
    void testRucSociedadPrivadaValido() {
        // 1790016919001 -> Pichincha, 3er dígito 9, dígito verificador 9, est 001
        ValidacionIdentificacionResponse resp = validadorService.validar("1790016919001", "RUC");
        assertTrue(resp.isValido());
        assertEquals("RUC_SOCIEDAD_PRIVADA", resp.getTipoEspecifico());
        assertEquals("Pichincha", resp.getProvincia());
    }

    @Test
    void testRucSociedadPublicaValido() {
        // 1760001550001 -> Pichincha, 3er dígito 6, dígito verificador en pos 9 es 5, est 0001
        ValidacionIdentificacionResponse resp = validadorService.validar("1760001550001", "RUC");
        assertTrue(resp.isValido());
        assertEquals("RUC_SOCIEDAD_PUBLICA", resp.getTipoEspecifico());
        assertEquals("Pichincha", resp.getProvincia());
    }

    @Test
    void testRucEstablecimientoInvalido000() {
        ValidacionIdentificacionResponse resp = validadorService.validar("1721264263000", "RUC");
        assertFalse(resp.isValido());
        assertTrue(resp.getMensaje().contains("000"));
    }
}
