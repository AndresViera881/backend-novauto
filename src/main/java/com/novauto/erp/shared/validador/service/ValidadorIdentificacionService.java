package com.novauto.erp.shared.validador.service;

import com.novauto.erp.shared.validador.dto.ValidacionIdentificacionResponse;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Servicio de arquitectura para la validación oficial de Cédulas y RUC de Ecuador.
 * Implementa los algoritmos estándar de Módulo 10 y Módulo 11 (SRI / Registro Civil).
 */
@Service
public class ValidadorIdentificacionService {

    private static final Map<String, String> PROVINCIAS = Map.ofEntries(
        Map.entry("01", "Azuay"), Map.entry("02", "Bolívar"), Map.entry("03", "Cañar"),
        Map.entry("04", "Carchi"), Map.entry("05", "Cotopaxi"), Map.entry("06", "Chimborazo"),
        Map.entry("07", "El Oro"), Map.entry("08", "Esmeraldas"), Map.entry("09", "Guayas"),
        Map.entry("10", "Imbabura"), Map.entry("11", "Loja"), Map.entry("12", "Los Ríos"),
        Map.entry("13", "Manabí"), Map.entry("14", "Morona Santiago"), Map.entry("15", "Napo"),
        Map.entry("16", "Pastaza"), Map.entry("17", "Pichincha"), Map.entry("18", "Tungurahua"),
        Map.entry("19", "Zamora Chinchipe"), Map.entry("20", "Galápagos"), Map.entry("21", "Sucumbíos"),
        Map.entry("22", "Orellana"), Map.entry("23", "Santo Domingo de los Tsáchilas"),
        Map.entry("24", "Santa Elena"), Map.entry("30", "Ecuatorianos en el Exterior")
    );

    /**
     * Valida una identificación según su tipo (CEDULA, RUC o PASAPORTE).
     */
    public ValidacionIdentificacionResponse validar(String identificacion, String tipo) {
        if (identificacion == null || identificacion.trim().isEmpty()) {
            return ValidacionIdentificacionResponse.error(tipo, "La identificación no puede estar vacía.");
        }

        String valor = identificacion.trim();
        String tipoNorm = (tipo != null) ? tipo.toUpperCase().trim() : "CEDULA";

        return switch (tipoNorm) {
            case "CEDULA" -> validarCedula(valor);
            case "RUC" -> validarRuc(valor);
            case "PASAPORTE" -> validarPasaporte(valor);
            default -> ValidacionIdentificacionResponse.error(tipoNorm, "Tipo de identificación no soportado: " + tipoNorm);
        };
    }

    /**
     * Validación de Cédula de Identidad de Ecuador (10 dígitos, Módulo 10).
     */
    public ValidacionIdentificacionResponse validarCedula(String cedula) {
        if (!cedula.matches("^\\d{10}$")) {
            return ValidacionIdentificacionResponse.error("CEDULA", "La cédula debe contener exactamente 10 dígitos numéricos.");
        }

        String provCode = cedula.substring(0, 2);
        String provincia = PROVINCIAS.get(provCode);
        if (provincia == null) {
            return ValidacionIdentificacionResponse.error("CEDULA", "El código de provincia (primeros 2 dígitos '" + provCode + "') no es válido en Ecuador.");
        }

        int tercerDigito = Character.getNumericValue(cedula.charAt(2));
        if (tercerDigito >= 6) {
            return ValidacionIdentificacionResponse.error("CEDULA", "El tercer dígito de una cédula debe ser menor a 6 (0 a 5).");
        }

        int[] coeficientes = {2, 1, 2, 1, 2, 1, 2, 1, 2};
        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int val = Character.getNumericValue(cedula.charAt(i)) * coeficientes[i];
            suma += (val >= 10) ? (val - 9) : val;
        }

        int residuo = suma % 10;
        int digitoVerificadorEsperado = (residuo == 0) ? 0 : (10 - residuo);
        int digitoVerificadorObtenido = Character.getNumericValue(cedula.charAt(9));

        if (digitoVerificadorEsperado != digitoVerificadorObtenido) {
            return ValidacionIdentificacionResponse.error("CEDULA",
                "Cédula inválida. El dígito verificador obtenido (" + digitoVerificadorObtenido + ") no coincide con el calculado (" + digitoVerificadorEsperado + ").");
        }

        return ValidacionIdentificacionResponse.exito(
            "CEDULA",
            "CEDULA_PERSONA_NATURAL",
            provincia,
            "Cédula válida de " + provincia + " (Ecuador)."
        );
    }

    /**
     * Validación de RUC de Ecuador (13 dígitos).
     * Soporta: Persona Natural, Sociedad Pública y Sociedad Privada/Jurídica.
     */
    public ValidacionIdentificacionResponse validarRuc(String ruc) {
        if (!ruc.matches("^\\d{13}$")) {
            return ValidacionIdentificacionResponse.error("RUC", "El RUC debe contener exactamente 13 dígitos numéricos.");
        }

        String provCode = ruc.substring(0, 2);
        String provincia = PROVINCIAS.get(provCode);
        if (provincia == null) {
            return ValidacionIdentificacionResponse.error("RUC", "El código de provincia (primeros 2 dígitos '" + provCode + "') no es válido en Ecuador.");
        }

        int tercerDigito = Character.getNumericValue(ruc.charAt(2));
        String establecimiento = ruc.substring(10);

        if ("000".equals(establecimiento)) {
            return ValidacionIdentificacionResponse.error("RUC", "El código de establecimiento de RUC (últimos 3 dígitos) no puede ser 000.");
        }

        if (tercerDigito < 6) {
            // RUC Persona Natural: Los primeros 10 dígitos deben conformar una Cédula válida
            ValidacionIdentificacionResponse valCedula = validarCedula(ruc.substring(0, 10));
            if (!valCedula.isValido()) {
                return ValidacionIdentificacionResponse.error("RUC", "RUC Persona Natural inválido: " + valCedula.getMensaje());
            }
            return ValidacionIdentificacionResponse.exito(
                "RUC",
                "RUC_PERSONA_NATURAL",
                provincia,
                "RUC Persona Natural válido (" + provincia + ", Est. " + establecimiento + ")."
            );
        } else if (tercerDigito == 6) {
            // RUC Sociedad Pública (Institución del Estado) - Módulo 11
            int[] coeficientes = {3, 2, 7, 6, 5, 4, 3, 2};
            int suma = 0;
            for (int i = 0; i < 8; i++) {
                suma += Character.getNumericValue(ruc.charAt(i)) * coeficientes[i];
            }

            int residuo = suma % 11;
            int digitoEsperado = (residuo == 0) ? 0 : (11 - residuo);
            if (digitoEsperado == 11) digitoEsperado = 0;
            int digitoObtenido = Character.getNumericValue(ruc.charAt(8));

            if (digitoEsperado != digitoObtenido) {
                return ValidacionIdentificacionResponse.error("RUC", "RUC Sociedad Pública inválido (dígito verificador incorrecto).");
            }

            return ValidacionIdentificacionResponse.exito(
                "RUC",
                "RUC_SOCIEDAD_PUBLICA",
                provincia,
                "RUC Institución Pública válido (" + provincia + ")."
            );
        } else if (tercerDigito == 9) {
            // RUC Sociedad Privada / Extranjera - Módulo 11
            int[] coeficientes = {4, 3, 2, 7, 6, 5, 4, 3, 2};
            int suma = 0;
            for (int i = 0; i < 9; i++) {
                suma += Character.getNumericValue(ruc.charAt(i)) * coeficientes[i];
            }

            int residuo = suma % 11;
            int digitoEsperado = (residuo == 0) ? 0 : (11 - residuo);
            if (digitoEsperado == 11) digitoEsperado = 0;
            int digitoObtenido = Character.getNumericValue(ruc.charAt(9));

            if (digitoEsperado != digitoObtenido) {
                return ValidacionIdentificacionResponse.error("RUC", "RUC Sociedad Privada inválido (dígito verificador incorrecto).");
            }

            return ValidacionIdentificacionResponse.exito(
                "RUC",
                "RUC_SOCIEDAD_PRIVADA",
                provincia,
                "RUC Sociedad Privada/Jurídica válido (" + provincia + ")."
            );
        } else {
            return ValidacionIdentificacionResponse.error("RUC", "El tercer dígito del RUC (" + tercerDigito + ") no corresponde a una estructura válida en Ecuador.");
        }
    }

    /**
     * Validación básica de Pasaporte (alfanumérico de 5 a 13 caracteres).
     */
    public ValidacionIdentificacionResponse validarPasaporte(String pasaporte) {
        if (!pasaporte.matches("^[a-zA-Z0-9]{5,13}$")) {
            return ValidacionIdentificacionResponse.error("PASAPORTE", "El pasaporte debe ser alfanumérico entre 5 y 13 caracteres.");
        }
        return ValidacionIdentificacionResponse.exito("PASAPORTE", "PASAPORTE", null, "Pasaporte válido.");
    }
}
