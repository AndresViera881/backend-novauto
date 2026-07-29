package com.novauto.erp.shared.validador.dto;

/**
 * Respuesta DTO para el resultado de validación de Cédula / RUC / Pasaporte.
 */
public class ValidacionIdentificacionResponse {

    private boolean valido;
    private String tipo;            // CEDULA, RUC, PASAPORTE
    private String tipoEspecifico;  // CEDULA_PERSONA_NATURAL, RUC_PERSONA_NATURAL, RUC_SOCIEDAD_PRIVADA, RUC_SOCIEDAD_PUBLICA, PASAPORTE
    private String provincia;        // Ej: Pichincha, Guayas, Azuay (si aplica)
    private String mensaje;          // Explicación amigable

    public ValidacionIdentificacionResponse() {}

    public ValidacionIdentificacionResponse(boolean valido, String tipo, String tipoEspecifico, String provincia, String mensaje) {
        this.valido = valido;
        this.tipo = tipo;
        this.tipoEspecifico = tipoEspecifico;
        this.provincia = provincia;
        this.mensaje = mensaje;
    }

    public static ValidacionIdentificacionResponse exito(String tipo, String tipoEspecifico, String provincia, String mensaje) {
        return new ValidacionIdentificacionResponse(true, tipo, tipoEspecifico, provincia, mensaje);
    }

    public static ValidacionIdentificacionResponse error(String tipo, String mensaje) {
        return new ValidacionIdentificacionResponse(false, tipo, "INVALIDO", null, mensaje);
    }

    public boolean isValido() { return valido; }
    public void setValido(boolean valido) { this.valido = valido; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getTipoEspecifico() { return tipoEspecifico; }
    public void setTipoEspecifico(String tipoEspecifico) { this.tipoEspecifico = tipoEspecifico; }

    public String getProvincia() { return provincia; }
    public void setProvincia(String provincia) { this.provincia = provincia; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}
