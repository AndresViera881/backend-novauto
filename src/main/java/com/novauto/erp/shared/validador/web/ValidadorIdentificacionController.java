package com.novauto.erp.shared.validador.web;

import com.novauto.erp.shared.validador.dto.ValidacionIdentificacionResponse;
import com.novauto.erp.shared.validador.service.ValidadorIdentificacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller para validación oficial en tiempo real de Cédula y RUC.
 */
@RestController
@RequestMapping("/api/validaciones")
public class ValidadorIdentificacionController {

    private final ValidadorIdentificacionService validadorService;

    public ValidadorIdentificacionController(ValidadorIdentificacionService validadorService) {
        this.validadorService = validadorService;
    }

    @GetMapping("/identificacion")
    public ResponseEntity<ValidacionIdentificacionResponse> validarIdentificacion(
            @RequestParam String identificacion,
            @RequestParam(defaultValue = "CEDULA") String tipo) {
        
        ValidacionIdentificacionResponse resultado = validadorService.validar(identificacion, tipo);
        return ResponseEntity.ok(resultado);
    }
}
