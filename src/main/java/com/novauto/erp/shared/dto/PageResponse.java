package com.novauto.erp.shared.dto;

import org.springframework.data.domain.Page;
import java.util.List;

/** Envoltura de paginación estándar para las respuestas de listado. */
public record PageResponse<T>(
    List<T> contenido,
    int pagina,
    int tamanio,
    long totalElementos,
    int totalPaginas
) {
    public static <T> PageResponse<T> de(Page<T> page) {
        return new PageResponse<>(
            page.getContent(), page.getNumber(), page.getSize(),
            page.getTotalElements(), page.getTotalPages()
        );
    }
}
