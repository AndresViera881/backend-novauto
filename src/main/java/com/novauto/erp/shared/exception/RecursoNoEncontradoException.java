package com.novauto.erp.shared.exception;

/** Se lanza cuando un recurso solicitado no existe (deriva en HTTP 404). */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) { super(mensaje); }
}
