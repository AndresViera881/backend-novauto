package com.novauto.erp.vehiculo.dto;

/** Foto de galería para el frontend. */
public record FotoResponse(
    Long id, Long archivoId, String url, Integer orden, boolean esPrincipal
) { }
