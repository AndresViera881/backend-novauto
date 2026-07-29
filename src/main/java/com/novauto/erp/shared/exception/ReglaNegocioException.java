package com.novauto.erp.shared.exception;

/** Violación de una regla de negocio (deriva en HTTP 409/400). */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) { super(mensaje); }
}
